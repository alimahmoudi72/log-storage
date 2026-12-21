package ir.jibit.logstorage.indexservice.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.jibit.logstorage.indexservice.Model.LogEntry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
public class IndexService {

    @Value("${index.name}")
    private String indexName;

    private final ElasticsearchService elasticsearchService;
    private final ObjectMapper objectMapper;

    public IndexService(ElasticsearchService elasticsearchService, ObjectMapper objectMapper) {
        this.elasticsearchService = elasticsearchService;
        this.objectMapper = objectMapper;
    }

    public void index(LogEntry logEntry) {

        Map<String, Object> docSource = objectMapper.convertValue(logEntry,
                new TypeReference<>() {
                });
        elasticsearchService.storeDocument(docSource, generateDocId(logEntry), indexName);
    }

    private String generateDocId(LogEntry entry) {
        return entry.getSource() + "-" +
                entry.getTimestamp().toEpochMilli() + "-" +
                UUID.randomUUID().toString().substring(0, 8);
    }


}
