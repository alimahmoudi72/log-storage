package ir.jibit.logstorage.searchservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.jibit.logstorage.searchservice.Model.LogSearchRequest;
import ir.jibit.logstorage.searchservice.Model.LogSearchResponse;
import ir.jibit.logstorage.searchservice.Service.SearchService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@Slf4j
@RestController
@RequestMapping("/api/v1/search")
@Validated
@Tag(name = "Search", description = "")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @Operation(
            summary = "Search log entries",
            description = "Retrieve list of log entries related to given query params",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successfully retrieved list"
                    ),
                    @ApiResponse(responseCode = "403", description = "Access denied"),
                    @ApiResponse(responseCode = "500", description = "Server error")
            }
    )
    @RequestMapping(value = "/", method = RequestMethod.GET)
    public ResponseEntity<LogSearchResponse> searchLogs(
            @RequestParam Instant startTime,
            @RequestParam Instant endTime,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String message,
            @RequestParam(required = false) String traceId,
            @Min(value = 0, message = "minimum page number must be 0")
            @Max(value = 100, message = "maximum page number must be 100")
            @RequestParam(defaultValue = "0") int page,
            @Min(value = 1, message = "minimum size of songs must be 1")
            @Max(value = 100, message = "maximum size of songs must be 100")
            @RequestParam(defaultValue = "20") int size) {

        LogSearchRequest request = LogSearchRequest.builder()
                .startTime(startTime)
                .endTime(endTime)
                .source(source)
                .level(level)
                .message(message)
                .traceId(traceId)
                .page(page)
                .size(size)
                .build();

        LogSearchResponse response = searchService.search(request);

        return ResponseEntity.ok(response);
    }

}
