package ir.jibit.logstorage.searchservice.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.bulk.BackoffPolicy;
import org.elasticsearch.action.bulk.BulkProcessor;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.unit.ByteSizeUnit;
import org.elasticsearch.common.unit.ByteSizeValue;
import org.elasticsearch.core.TimeValue;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ElasticsearchService {
    private final RestHighLevelClient client;
    private BulkProcessor bulkProcessor;


    @PostConstruct()
    private void init() {
        log.info("Building elasticsearch client...");
        try {
            buildBulkP();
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

    public ElasticsearchService(RestHighLevelClient client) {
        this.client = client;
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

    public SearchResponse executeQuery(SearchRequest searchRequest) {
        try {
            return client.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
        return null;
    }


}
