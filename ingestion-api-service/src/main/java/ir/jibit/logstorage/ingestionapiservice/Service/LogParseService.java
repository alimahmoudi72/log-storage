package ir.jibit.logstorage.ingestionapiservice.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ir.jibit.logstorage.ingestionapiservice.exception.InternalServiceException;
import ir.jibit.logstorage.ingestionapiservice.model.LogEntry;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;

@Slf4j
@Service
public class LogParseService {
    private final ObjectMapper objectMapper;

    public LogParseService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public LogEntry parseLogEntry(String rawLog, String source) {
        try {
            LogEntry entry = objectMapper.readValue(rawLog, LogEntry.class);
            if (entry.getTimestamp() == null) {
                entry.setTimestamp(Instant.now());
            }

            if (StringUtils.isNotEmpty(entry.getLevel())) {
                entry.setLevel(entry.getLevel().toUpperCase());
            }

            if (entry.getSource() == null) {
                entry.setSource(source);
            }
            return entry;
        } catch (JsonProcessingException ex) {
            throw new InternalServiceException("Failed to parse log: " + rawLog);
        }
    }
}
