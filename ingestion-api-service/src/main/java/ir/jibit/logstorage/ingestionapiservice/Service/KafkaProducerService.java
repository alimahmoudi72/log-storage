package ir.jibit.logstorage.ingestionapiservice.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import ir.jibit.logstorage.ingestionapiservice.model.LogEntry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class KafkaProducerService {
    @Value(value = "${kafka.topic}")
    private String topic;

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public KafkaProducerService(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void send(LogEntry logEntry) {
        try {
            String jsonValue = objectMapper.writeValueAsString(logEntry);
            CompletableFuture<SendResult<String, String>> future =
                    kafkaTemplate.send(topic, jsonValue);
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Message sent successfully with offset = {}", result.getRecordMetadata().offset());
                } else {
                    log.error("Unable to send message = {} dut to: {}", logEntry.toString(), ex.getMessage());
                }
            });
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }


    }

}
