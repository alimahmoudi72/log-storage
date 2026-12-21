package ir.jibit.logstorage.searchservice.Model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogSearchRequest {
    private Instant startTime;
    private Instant endTime;
    private String source;
    private String level;
    private String message;
    private String traceId;
    private int page;
    private int size;
    @Builder.Default
    private String sortField = "@timestamp";
    @Builder.Default
    private String sortOrder = "desc";

}
