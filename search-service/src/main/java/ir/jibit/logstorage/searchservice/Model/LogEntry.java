package ir.jibit.logstorage.searchservice.Model;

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
    private Instant timestamp;
    private String source;
    private String application;
    private String level;
    private String message;
    private String requestId;
    private String traceId;
    private String spanId;
}
