package com.bengkel.inventory.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.bengkel.inventory.common.response.ErrorResponse;
import com.bengkel.inventory.common.response.FieldErrorDetail;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void validationError_hasPrdErrorFormat() throws Exception {
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new FieldError("request", "jumlah", "Jumlah harus lebih dari 0"));
        MethodArgumentNotValidException exception = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<ErrorResponse> response = handler.handleMethodArgumentNotValid(exception);
        ErrorResponse body = response.getBody();
        String json = new ObjectMapper().findAndRegisterModules().writeValueAsString(body);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("VALIDATION_ERROR", body.code());
        assertEquals("Data tidak valid", body.message());
        assertEquals(List.of(new FieldErrorDetail("jumlah", "Jumlah harus lebih dari 0")), body.errors());
        assertTrue(json.contains("\"timestamp\":"));
        assertTrue(json.contains("\"status\":400"));
        assertTrue(json.contains("\"errors\":[{"));
    }

    @Test
    void notFoundError_hasPrdErrorFormat() {
        ResponseEntity<ErrorResponse> response = handler.handleNotFound(new ResourceNotFoundException("Data barang tidak ditemukan"));

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("NOT_FOUND", response.getBody().code());
        assertEquals("Data barang tidak ditemukan", response.getBody().message());
        assertTrue(response.getBody().errors().isEmpty());
    }
}
