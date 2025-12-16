package vn.hanu.fit.ati.sandra.core;

import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import vn.hanu.fit.ati.sandra.exception.TranscriptionException;

import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Validation errors (DTOs)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(
            MethodArgumentNotValidException ex) {

        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        fe -> fe.getField(),
                        fe -> Objects.requireNonNullElse(fe.getDefaultMessage(), "Invalid value")
                ));

        Map<String, Object> body = Map.of(
                "error", "Validation failed",
                "fields", fieldErrors,
                "timestamp", new Date()
        );

        return ResponseEntity.badRequest().body(body);
    }

    // IllegalArgumentException (from service)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArg(IllegalArgumentException ex) {
        return ResponseEntity.badRequest()
                .body(Map.of("error", ex.getMessage()));
    }

    // Fallback for unexpected errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleAll(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Unexpected error occurred"));
    }

    @ExceptionHandler(IOException.class)
    public ResponseEntity<Map<String, String>> handleIO(IOException ex) {
        return ResponseEntity.status(500)
            .body(Map.of("error", "Audio processing failed: " + ex.getMessage()));
    }

    @ExceptionHandler(TranscriptionException.class)
    public ResponseEntity<String> handleTranscriptionError(TranscriptionException ex) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Unable to transcribe audio at this time. Please try again later.");
    }
}
