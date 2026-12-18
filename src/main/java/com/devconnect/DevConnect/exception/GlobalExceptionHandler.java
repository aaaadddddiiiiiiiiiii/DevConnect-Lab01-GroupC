package com.devconnect.DevConnect.exception;

import com.devconnect.DevConnect.dto.ErrorResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);


    // =========================================================================
    // 400 Bad Request — Validation Failures
    // =========================================================================

    /**
     * Handles constraint violations triggered by {@code @Valid} on controller
     * method parameters (Bean Validation / JSR-380).
     *
     * Spring throws this exception when one or more {@code @NotBlank}, {@code @Email},
     * {@code @Size}, etc. constraints fail on a deserialized request body.
     *
     * The response includes an {@code errors} map: field name -> first violation message.
     * If a field has multiple violations, only the first is included for brevity —
     * the client should fix one error at a time and resubmit.
     *
     * HTTP 400 Bad Request.
     */
    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorResponseDTO> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {

        // Collect field errors into a map: field name -> first error message
        // LinkedHashMap preserves insertion order so the client gets errors in
        // the same order they appear in the DTO class.
        Map<String, String> fieldErrors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(fieldError -> {
            fieldErrors.put(fieldError.getField(),
                    fieldError.getDefaultMessage());
        });

        log.warn("Validattion failed for request to {}: {} field error(s)",
                request.getRequestURI(), fieldErrors.size());


        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
            HttpStatus.BAD_REQUEST.value(),
            HttpStatus.BAD_REQUEST.getReasonPhrase(),
            "Validation of fields failed in the HttpRequest. See 'errors' for details.'",
            request.getRequestURI(),
                fieldErrors
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handles {@link UnauthorizedActionException} thrown by the service layer
     * when a developer attempts an action they are not permitted to perform.
     *
     * HTTP 403 Forbidden.
     *
     * Note on 401 vs 403:
     *   - 401 Unauthorized: The client has not provided credentials (not logged in).
     *   - 403 Forbidden: The client is authenticated but does not have permission.
     *
     * DevConnect does not yet have authentication, so 403 is used for all
     * authorization failures.
     */
    @ExceptionHandler(UnauthorizedActionException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnauthorizedAction(
            UnauthorizedActionException ex,
            HttpServletRequest request) {

        log.warn("Unauthorized action attempt on {}: {}", request.getRequestURI(), ex.getMessage());

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.FORBIDDEN.value(),
                HttpStatus.FORBIDDEN.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    // 404 Not Found — unknown developer / project ID
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleResourceNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    // 409 Conflict — duplicate email / phone number / project title
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponseDTO> handleDuplicateResource(
            DuplicateResourceException ex,
            HttpServletRequest request) {

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    // 400 Bad Request — blank skill in a search, malformed JSON body,
    // missing ?skill= parameter, or a non-numeric id like /developers/abc
    @ExceptionHandler({
            IllegalArgumentException.class,
            org.springframework.http.converter.HttpMessageNotReadableException.class,
            org.springframework.web.bind.MissingServletRequestParameterException.class,
            org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponseDTO> handleBadRequest(
            Exception ex,
            HttpServletRequest request) {

        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    // =========================================================================
    // 500 Internal Server Error — Catch-All
    // =========================================================================

    /**
     * Catch-all handler for any exception not handled by a more specific handler above.
     *
     * HTTP 500 Internal Server Error.
     *
     * CRITICAL SECURITY NOTE:
     * This handler MUST NOT expose {@code ex.getMessage()} or any part of the
     * exception to the client. The message might contain:
     *   - Database connection strings
     *   - SQL queries (if a JDBC exception propagates)
     *   - Internal class names and package paths
     *   - Stack frame information
     *   - Sensitive user data that was part of a failed operation
     *
     * All of this information is useful for an attacker performing reconnaissance.
     * The safe practice is:
     *   1. Log the full exception server-side (with stack trace) at ERROR level.
     *   2. Return a completely generic message to the client.
     *
     * The client knows the server had an unexpected problem. That is enough.
     * The engineering team investigates via server logs.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        // Log the full exception with stack trace — this is what the engineering team
        // will use to diagnose the problem. This line is what saves you at 2 AM.
        log.error("Unexpected error processing request to {}: {}",
                request.getRequestURI(), ex.getMessage(), ex);

        // Return a generic, safe message. Never return ex.getMessage() here.
        ErrorResponseDTO errorResponse = new ErrorResponseDTO(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "An unexpected error occurred. Our team has been notified. " +
                        "Please try again later.",
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }


}
