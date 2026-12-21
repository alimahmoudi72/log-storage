package ir.jibit.logstorage.indexservice.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.bulk.BackoffPolicy;
import org.elasticsearch.action.bulk.BulkProcessor;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.indices.CreateIndexRequest;
import org.elasticsearch.client.indices.GetIndexRequest;
import org.elasticsearch.common.unit.ByteSizeUnit;
import org.elasticsearch.common.unit.ByteSizeValue;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.xcontent.XContentType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ElasticsearchService {
    private final RestHighLevelClient client;
    private BulkProcessor bulkProcessor;
    private final ObjectMapper objectMapper;

    @Value("${index.name}")
    private String indexName;

    public ElasticsearchService(RestHighLevelClient client, ObjectMapper objectMapper) {
        this.client = client;
        this.objectMapper = objectMapper;
    }

    @PostConstruct()
    private void init() {
        log.info("Building elasticsearch client...");
        try {
            buildBulkP();
            checkAndCreateIndex(indexName);
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            log.info("Building elasticsearch client failed!");
        }
        log.info("Elasticsearch client built.");

    }

    @PreDestroy
    private void close() {
        log.info("Closing elasticsearch client...");
        try {
            closeBulkP();
            closeClient();
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            log.info("Closing elasticsearch client failed!");
        }
        log.info("Elasticsearch client closed.");
    }

    private void buildBulkP() {
        BulkProcessor.Listener listener = new BulkProcessor.Listener() {
            @Override
            public void beforeBulk(long executionId, BulkRequest request) {
                log.info("before bulk - executionId: " + executionId);
            }

            @Override
            public void afterBulk(long executionId, BulkRequest request,
                                  BulkResponse response) {
                log.info("after bulk - executionId: " + executionId);
            }

            @Override
            public void afterBulk(long executionId, BulkRequest request,
                                  Throwable failure) {
                log.error(failure.getMessage(), failure);
                log.info("after bulk - failed - executionId: " + executionId);
            }
        };

        BulkProcessor.Builder builder = BulkProcessor.builder(
                        (request, bulkListener) -> client.bulkAsync(request, RequestOptions.DEFAULT, bulkListener), listener)
                .setBulkActions(5000)
                .setBulkSize(new ByteSizeValue(5L, ByteSizeUnit.MB))
                .setConcurrentRequests(10)
                .setFlushInterval(TimeValue.timeValueSeconds(10L))
                .setBackoffPolicy(BackoffPolicy.constantBackoff(TimeValue.timeValueSeconds(1L), 3));
        bulkProcessor = builder.build();
    }

    private void closeBulkP() throws InterruptedException {
        if (bulkProcessor != null) {
            bulkProcessor.awaitClose(30L, TimeUnit.SECONDS);
        }
    }

    public void closeClient() throws IOException {
        client.close();

    }

    /**
     * stores the given model to elasticsearch.
     *
     * @param docSource
     * @param indexName
     */
    public void storeDocument(Map<String, Object> docSource, String id, String indexName) {
        try {
            String jsonInString = objectMapper.writeValueAsString(docSource);
            IndexRequest indexRequest = new IndexRequest(indexName).source(jsonInString, XContentType.JSON);
            indexRequest.id(id);
            bulkProcessor.add(indexRequest);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * creates index mapping in first startup
     */
    public void checkAndCreateIndex(String indexName) {
        try {

            GetIndexRequest request = new GetIndexRequest(indexName);
            boolean exists = client.indices().exists(request, RequestOptions.DEFAULT);
            if (!exists) {
                log.info("index does not exists.");
                log.info("creating index...");
                createIndex(indexName);
            }
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
    }

    private void createIndex(String indexName) {
        try {
            InputStream resource = new ClassPathResource(
                    "index-mapping.json").getInputStream();
            String mappingJson = "";
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource))) {
                mappingJson = reader.lines()
                        .collect(Collectors.joining());
            }

            if (StringUtils.isNotEmpty(mappingJson)) {
                CreateIndexRequest request = new CreateIndexRequest(indexName);
                request.source(mappingJson, XContentType.JSON);
                client.indices().create(request, RequestOptions.DEFAULT);
            }
            log.info("index created.");

        } catch (Exception ex) {
            log.info("failed to create index.");
            log.error(ex.getMessage(), ex);
        }
    }
}
