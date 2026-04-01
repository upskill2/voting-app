package com.voting.app.handler;

import com.voting.app.dto.response.ErrorResponse;
import com.voting.app.exception.AlreadyVotedException;
import com.voting.app.exception.CandidateNotFoundException;
import com.voting.app.exception.DuplicateEmailException;
import com.voting.app.exception.ElectionNotFoundException;
import com.voting.app.exception.ElectionNotOpenException;
import com.voting.app.exception.VoterBlockedException;
import com.voting.app.exception.VoterNotFoundException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({VoterNotFoundException.class, ElectionNotFoundException.class, CandidateNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(VoterBlockedException.class)
    public ResponseEntity<ErrorResponse> handleVoterBlocked(VoterBlockedException ex) {
        log.warn("Voter blocked: {}", ex.getMessage());
        return buildError(HttpStatusCode.valueOf(422), ex.getMessage());
    }

    @ExceptionHandler({AlreadyVotedException.class, ElectionNotOpenException.class,
            DuplicateEmailException.class, OptimisticLockingFailureException.class,
            DuplicateKeyException.class})
    public ResponseEntity<ErrorResponse> handleConflict(RuntimeException ex) {
        log.warn("Conflict: {}", ex.getMessage());
        String message = switch (ex) {
            case OptimisticLockingFailureException _ -> "The resource was modified concurrently. Please retry.";
            case DuplicateKeyException _ -> "A resource with that unique value already exists.";
            default -> ex.getMessage();
        };
        return buildError(HttpStatus.CONFLICT, message);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        log.warn("Validation failed: {}", ex.getMessage());
        Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "invalid",
                        (first, second) -> first
                ));
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation failed", fieldErrors, Instant.now()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());
        Map<String, String> fieldErrors = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        cv -> cv.getPropertyPath().toString(),
                        cv -> cv.getMessage() != null ? cv.getMessage() : "invalid",
                        (first, second) -> first
                ));
        return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation failed", fieldErrors, Instant.now()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
    }

    private ResponseEntity<ErrorResponse> buildError(HttpStatusCode status, String message) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), message, Map.of(), Instant.now()));
    }
}

