package com.bengkel.inventory.exception;

import com.bengkel.inventory.common.response.ErrorResponse;
import com.bengkel.inventory.common.response.FieldErrorDetail;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.HttpMediaTypeNotSupportedException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
        List<FieldErrorDetail> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(this::toFieldError)
                .toList();
        return response(ErrorCode.VALIDATION_ERROR, errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException exception) {
        List<FieldErrorDetail> errors = exception.getConstraintViolations().stream()
                .map(violation -> new FieldErrorDetail(violation.getPropertyPath().toString(), violation.getMessage()))
                .toList();
        return response(ErrorCode.VALIDATION_ERROR, errors);
    }

    @ExceptionHandler({org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
            org.springframework.web.bind.MissingServletRequestParameterException.class,
            org.springframework.web.method.annotation.HandlerMethodValidationException.class,
            java.time.DateTimeException.class})
    public ResponseEntity<ErrorResponse> handleParameter(Exception exception) {
        return response(ErrorCode.VALIDATION_ERROR, "Periksa ID, angka, tanggal dan filter yang dikirim.", List.of());
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleUnknownRoute(Exception exception) {
        return response(ErrorCode.NOT_FOUND, List.of());
    }

    @ExceptionHandler(org.springframework.web.HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethod(Exception exception) {
        return response(ErrorCode.METHOD_NOT_ALLOWED, List.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableMessage(HttpMessageNotReadableException exception) {
        return response(ErrorCode.VALIDATION_ERROR, List.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException exception) {
        return response(ErrorCode.UNSUPPORTED_MEDIA_TYPE, List.of());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException exception) {
        return response(ErrorCode.NOT_FOUND, exception.getMessage(), List.of());
    }

    @ExceptionHandler({DuplicateDataException.class, DataIntegrityViolationException.class})
    public ResponseEntity<ErrorResponse> handleDuplicate(Exception exception) {
        if (exception instanceof DataIntegrityViolationException failure
                && !(failure.getMostSpecificCause() instanceof java.sql.SQLException sql && sql.getErrorCode() == 1062)) {
            return response(ErrorCode.VALIDATION_ERROR, "Data melanggar batas atau relasi database.", List.of());
        }
        String message = exception instanceof BusinessException businessException
                ? businessException.getMessage() : ErrorCode.DUPLICATE_DATA.defaultMessage();
        return response(ErrorCode.DUPLICATE_DATA, message, List.of());
    }

    @ExceptionHandler(InsufficientStockException.class)
    public ResponseEntity<ErrorResponse> handleInsufficientStock(InsufficientStockException exception) {
        return response(ErrorCode.INSUFFICIENT_STOCK, exception.getMessage(), List.of());
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException exception) {
        return response(ErrorCode.INVALID_CREDENTIALS, List.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException exception) {
        return response(ErrorCode.FORBIDDEN, List.of());
    }

    @ExceptionHandler({PessimisticLockingFailureException.class, OptimisticLockingFailureException.class})
    public ResponseEntity<ErrorResponse> handleConcurrentUpdate(Exception exception) {
        return response(ErrorCode.CONCURRENT_UPDATE, List.of());
    }

    @ExceptionHandler({CannotGetJdbcConnectionException.class,
            org.springframework.transaction.CannotCreateTransactionException.class,
            org.springframework.dao.DataAccessResourceFailureException.class})
    public ResponseEntity<ErrorResponse> handleDatabaseUnavailable(Exception exception) {
        LOGGER.error("Database connection unavailable", exception);
        return response(ErrorCode.DATABASE_ERROR, List.of());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException exception) {
        return response(exception.getErrorCode(), exception.getMessage(), List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception exception) {
        LOGGER.error("Unhandled request error", exception);
        return response(ErrorCode.INTERNAL_ERROR, List.of());
    }

    private FieldErrorDetail toFieldError(FieldError error) {
        return new FieldErrorDetail(error.getField(), error.getDefaultMessage());
    }

    private ResponseEntity<ErrorResponse> response(ErrorCode errorCode, List<FieldErrorDetail> errors) {
        return response(errorCode, errorCode.defaultMessage(), errors);
    }

    private ResponseEntity<ErrorResponse> response(ErrorCode errorCode, String message, List<FieldErrorDetail> errors) {
        ErrorResponse body = new ErrorResponse(java.time.Instant.now(), errorCode.status().value(),
                errorCode.name(), message, errors);
        return ResponseEntity.status(errorCode.status()).body(body);
    }
}
