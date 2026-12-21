package ir.jibit.logstorage.searchservice.adviec;


import ir.jibit.logstorage.searchservice.Model.error.ApiError;
import ir.jibit.logstorage.searchservice.Model.error.ValidationError;
import ir.jibit.logstorage.searchservice.exception.InternalServiceException;
import ir.jibit.logstorage.searchservice.exception.InvalidRequestException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

@RestControllerAdvice
@Slf4j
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


    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex) {
        ValidationError validationError = new ValidationError("", "Invalid Request Data, Your request is either missing required data or contains invalid values");
        ex.getConstraintViolations().forEach(v -> {
            String field = v.getPropertyPath().toString();
            validationError.addError(field, v.getMessage());
        });
        return new ResponseEntity<>(validationError, HttpStatus.BAD_REQUEST);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, @NonNull HttpHeaders headers,
                                                                  @NonNull HttpStatusCode httpStatusCode, WebRequest request) {
        ValidationError validationError = new ValidationError(request.getDescription(false), "Invalid Request Data, Your request is either missing required data or contains invalid values");
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        List<ObjectError> globalErrors = ex.getBindingResult().getGlobalErrors();
        fieldErrors.forEach(fieldError -> validationError.addError(fieldError.getField(), fieldError.getDefaultMessage()));
        globalErrors.forEach(globalError -> validationError.addError(globalError.getObjectName(), globalError.getDefaultMessage()));
        return new ResponseEntity<>(validationError, HttpStatus.BAD_REQUEST);
    }
}
