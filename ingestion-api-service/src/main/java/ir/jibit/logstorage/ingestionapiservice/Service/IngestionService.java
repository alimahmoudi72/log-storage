package ir.jibit.logstorage.ingestionapiservice.Service;

import ir.jibit.logstorage.ingestionapiservice.exception.InvalidRequestException;
import ir.jibit.logstorage.ingestionapiservice.model.LogEntry;
import ir.jibit.logstorage.ingestionapiservice.model.LogRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
public class IngestionService {

    private final LogParseService parseService;
    private final KafkaProducerService kafkaService;

    private static final int MAX_DAYS_OLD = 7;
    private static final Duration MAX_AGE = Duration.ofDays(MAX_DAYS_OLD);

    public IngestionService(LogParseService parseService, KafkaProducerService kafkaService) {
        this.parseService = parseService;
        this.kafkaService = kafkaService;
    }

    @Async
    public void ingest(List<LogRequest> logRequests) {
        for (LogRequest logRequest : logRequests) {
            LogEntry entry = parseService.parseLogEntry(logRequest.getRawLog(), logRequest.getSource());
            if (!isValidLogTimestamp(entry.getTimestamp())) {
                throw new InvalidRequestException("Invalid log timestamp, older than 7 days");
            }
            kafkaService.send(entry);
        }
    }

    public boolean isValidLogTimestamp(Instant timestamp) {
        Instant nowUtc = Instant.now();
        Instant minAllowedTime = nowUtc.minus(MAX_AGE);
        // older than 7 days
        return !timestamp.isBefore(minAllowedTime);
    }

}
