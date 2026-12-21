package ir.jibit.logstorage.searchservice.Model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogSearchResponse {
    private List<LogEntry> logs;
    private long totalHits;
    private int page;
    private int size;
    private long took;
}
