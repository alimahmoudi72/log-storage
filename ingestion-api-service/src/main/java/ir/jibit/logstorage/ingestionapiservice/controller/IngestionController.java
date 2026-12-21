package ir.jibit.logstorage.ingestionapiservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import ir.jibit.logstorage.ingestionapiservice.Service.IngestionService;
import ir.jibit.logstorage.ingestionapiservice.model.LogRequest;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ingestion")
@Tag(name = "Ingestion", description = "Ingestion API")
public class IngestionController {

    private final IngestionService ingestionService;

    public IngestionController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @Operation(
            summary = "Ingest source service name and raw log entry as a json string to process and save on elastic",
            description = "raw log json text fields: timestamp, source,application, level, message, requestId, traceId, spanId",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successfully retrieved list"
                    ),
                    @ApiResponse(responseCode = "403", description = "Access denied"),
                    @ApiResponse(responseCode = "500", description = "Server error")
            }
    )
    @RequestMapping(value = "/", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
    public void ingest(@RequestBody List<LogRequest> logRequestList) {
        ingestionService.ingest(logRequestList);
    }

}
