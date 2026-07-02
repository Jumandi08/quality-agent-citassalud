package org.ups.citassaludservice.infrastructure.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.ups.citassaludservice.adapters.rest.generated.model.ErrorResponse;
import org.ups.citassaludservice.adapters.rest.generated.model.FranjaNoDisponibleResponse;
import org.ups.citassaludservice.adapters.rest.mapper.CitaMapper;
import org.ups.citassaludservice.domain.exception.FranjaNoDisponibleException;
import org.ups.citassaludservice.domain.exception.MedicoNotFoundException;

import java.time.OffsetDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final CitaMapper citaMapper;

    public GlobalExceptionHandler(CitaMapper citaMapper) {
        this.citaMapper = citaMapper;
    }

    @ExceptionHandler(MedicoNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleMedicoNotFound(MedicoNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(errorResponse(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    @ExceptionHandler(FranjaNoDisponibleException.class)
    public ResponseEntity<FranjaNoDisponibleResponse> handleFranjaNoDisponible(FranjaNoDisponibleException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(citaMapper.toFranjaNoDisponibleResponse(ex));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage()));
    }

    private ErrorResponse errorResponse(HttpStatus status, String message) {
        var response = new ErrorResponse();
        response.setTimestamp(OffsetDateTime.now());
        response.setStatus(status.value());
        response.setError(status.getReasonPhrase());
        response.setMessage(message);
        return response;
    }
}
