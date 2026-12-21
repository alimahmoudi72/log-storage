package ir.jibit.logstorage.searchservice.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.jibit.logstorage.searchservice.Model.LogEntry;
import ir.jibit.logstorage.searchservice.Model.LogSearchRequest;
import ir.jibit.logstorage.searchservice.Model.LogSearchResponse;
import ir.jibit.logstorage.searchservice.exception.InvalidRequestException;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class SearchService {
    private final ElasticsearchService elasticsearchService;
    private final ObjectMapper objectMapper;

    @Value("${index.name}")
    private String indexName;

    public SearchService(ElasticsearchService elasticsearchService, ObjectMapper objectMapper) {
        this.elasticsearchService = elasticsearchService;
        this.objectMapper = objectMapper;
    }


    public LogSearchResponse search(LogSearchRequest request) {

        if (request.getStartTime().isAfter(request.getEndTime())) {
            throw new InvalidRequestException("Start time must be before end time");
        }

        SearchRequest searchRequest = buildSearchRequest(request);

        long startTime = System.currentTimeMillis();
        SearchResponse response = elasticsearchService.executeQuery(searchRequest);
        long took = System.currentTimeMillis() - startTime;

        log.info("Search executed: totalHits={}, took={}ms",
                Objects.requireNonNull(response.getHits().getTotalHits()).value, took);

        List<LogEntry> logs = parseSearchResults(response);

        return LogSearchResponse.builder()
                .logs(logs)
                .totalHits(response.getHits().getTotalHits().value)
                .page(request.getPage())
                .size(request.getSize())
                .took(took)
                .build();
    }

    private SearchRequest buildSearchRequest(LogSearchRequest request) {
        SearchRequest searchRequest = new SearchRequest(indexName);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();

        // Time range filter
        boolQuery.filter(QueryBuilders.rangeQuery("@timestamp")
                .gte(request.getStartTime().toString())
                .lte(request.getEndTime().toString()));

        // Source filter
        if (request.getSource() != null && !request.getSource().isEmpty()) {
            BoolQueryBuilder sourceQuery = QueryBuilders.boolQuery()
                    .should(QueryBuilders.termQuery("source.keyword", request.getSource()))
                    .should(QueryBuilders.termQuery("source", request.getSource()))
                    .minimumShouldMatch(1);
            boolQuery.filter(sourceQuery);
        }


        // Level filter
        if (request.getLevel() != null && !request.getLevel().isEmpty()) {
            BoolQueryBuilder levelQuery = QueryBuilders.boolQuery()
                    .should(QueryBuilders.termQuery("level.keyword", request.getLevel().toUpperCase()))
                    .should(QueryBuilders.termQuery("level", request.getLevel().toUpperCase()))
                    .minimumShouldMatch(1);
            boolQuery.filter(levelQuery);
        }

        // Full-text search on message
        if (request.getMessage() != null && !request.getMessage().isEmpty()) {
            boolQuery.must(QueryBuilders.matchQuery("message", request.getMessage()));
        }

        // Level filter
        if (request.getTraceId() != null && !request.getTraceId().isEmpty()) {
            boolQuery.filter(QueryBuilders.termQuery("traceId", request.getTraceId()));
        }


        sourceBuilder.query(boolQuery);
        sourceBuilder.from(request.getPage() * request.getSize());
        sourceBuilder.size(request.getSize());

        SortOrder sortOrder = "asc".equalsIgnoreCase(request.getSortOrder())
                ? SortOrder.ASC : SortOrder.DESC;
        sourceBuilder.sort(request.getSortField(), sortOrder);
        sourceBuilder.trackTotalHits(true);

        searchRequest.source(sourceBuilder);

        return searchRequest;
    }

    private List<LogEntry> parseSearchResults(SearchResponse response) {
        List<LogEntry> logs = new ArrayList<>();

        for (SearchHit hit : response.getHits().getHits()) {
            try {
                String sourceJson = hit.getSourceAsString();
                LogEntry entry = objectMapper.readValue(sourceJson, LogEntry.class);
                logs.add(entry);
            } catch (JsonProcessingException e) {
                log.error("Failed to parse log entry from Elastic: {}", hit.getSourceAsString(), e);
            }
        }

        return logs;
    }
}
