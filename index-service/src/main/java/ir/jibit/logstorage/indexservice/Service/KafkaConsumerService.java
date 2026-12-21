package ir.jibit.logstorage.indexservice.Service;

import ir.jibit.logstorage.indexservice.Model.LogEntry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class KafkaConsumerService {

    private final IndexService indexService;

    public KafkaConsumerService(IndexService indexService) {
        this.indexService = indexService;
    }

    @KafkaListener(topics = "${kafka.topic}", groupId = "log-consumer-group")
    public void newProductListener(LogEntry logEntry) {
        log.info("Get request from Front 'save log entry'{}", logEntry.toString());
        indexService.index(logEntry);
    }
}
