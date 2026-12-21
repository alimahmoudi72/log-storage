package ir.jibit.logstorage.ingestionapiservice.adviec;


import ir.jibit.logstorage.ingestionapiservice.exception.InternalServiceException;
import ir.jibit.logstorage.ingestionapiservice.exception.InvalidRequestException;
import ir.jibit.logstorage.ingestionapiservice.model.ApiError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GeneralExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ApiError> handleInvalidRequest(InvalidRequestException e, WebRequest webRequest) {
        log.error(e.getMessage(), e);
        return new ResponseEntity<>(
                new ApiError("INVALID_REQUEST", e.getMessage(), webRequest.getDescription(false)),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(InternalServiceException.class)
    public ResponseEntity<ApiError> handleInternalServiceException(InternalServiceException e, WebRequest webRequest) {
        log.error(e.getMessage(), e);
        return new ResponseEntity<>(
                new ApiError("INTERNAL_SERVER_ERROR", e.getMessage(), webRequest.getDescription(false)),
                HttpStatus.INTERNAL_SERVER_ERROR
        );
    }
}
