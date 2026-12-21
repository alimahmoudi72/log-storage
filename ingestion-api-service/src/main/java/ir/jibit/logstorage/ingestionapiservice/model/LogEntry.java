package ir.jibit.logstorage.ingestionapiservice.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class LogEntry implements Serializable {
    @JsonProperty("@timestamp")
    @JsonAlias("timestamp")
    private Instant timestamp;
    private String source;
    private String application;
    private String level;
    private String message;
    private String requestId;
    private String traceId;
    private String spanId;
}
