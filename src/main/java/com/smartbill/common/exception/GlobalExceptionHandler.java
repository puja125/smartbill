package com.smartbill.common.exception;

import com.smartbill.customer.exception.CustomerNotFoundException;
import com.smartbill.customer.exception.DuplicateCustomerCodeException;
import com.smartbill.customer.exception.DuplicateCustomerEmailException;
import com.smartbill.merchant.exception.MerchantAlreadyExistsException;
import com.smartbill.merchant.exception.MerchantEmailAlreadyExistsException;
import com.smartbill.merchant.exception.MerchantNotFoundException;
import com.smartbill.security.keycloak.exception.KeycloakProvisioningException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MerchantNotFoundException.class)
    public ResponseEntity<ApiError> handleMerchantNotFound(
            MerchantNotFoundException ex,
            HttpServletRequest request) {

        log.error("Merchant not found", ex);

        return buildError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI(),
                List.of()
        );
    }

    @ExceptionHandler({
            MerchantAlreadyExistsException.class,
            MerchantEmailAlreadyExistsException.class
    })
    public ResponseEntity<ApiError> handleConflict(
            RuntimeException ex,
            HttpServletRequest request) {

        log.warn(ex.getMessage());

        return buildError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request.getRequestURI(),
                List.of()
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(this::formatFieldError)
                .toList();

        return buildError(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request.getRequestURI(),
                errors
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request) {

        List<String> errors = ex.getConstraintViolations()
                .stream()
                .map(v -> v.getPropertyPath() + " " + v.getMessage())
                .toList();

        return buildError(
                HttpStatus.BAD_REQUEST,
                "Constraint violation",
                request.getRequestURI(),
                errors
        );
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ApiError> handleCustomerNotFound(
            CustomerNotFoundException ex,
            HttpServletRequest request) {

        log.error("Customer not found", ex);

        return buildError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI(),
                List.of()
        );
    }

    @ExceptionHandler(KeycloakProvisioningException.class)
    public ResponseEntity<ApiError> handleKeycloakProvisioning(
            KeycloakProvisioningException ex,
            HttpServletRequest request) {

        log.error("Keycloak user provisioning failed", ex);

        return buildError(
                HttpStatus.BAD_GATEWAY,
                "Identity provider operation failed.",
                request.getRequestURI(),
                List.of()
        );
    }

    @ExceptionHandler(DuplicateCustomerCodeException.class)
    public ResponseEntity<ApiError> handleDuplicateCustomerCodeException(
            DuplicateCustomerCodeException ex,
            HttpServletRequest request) {

        log.error("Duplicate Customer found", ex);

        return buildError(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request.getRequestURI(),
                List.of()
        );
    }


    @ExceptionHandler(DuplicateCustomerEmailException.class)
    public ResponseEntity<ApiError> handleDuplicateCustomerEmailException(
            DuplicateCustomerEmailException ex,
            HttpServletRequest request) {

        log.warn("Duplicate Customer Email found", ex);

        return buildError(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI(),
                List.of()
        );
    }


    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ApiError> handleAuthorizationDenied(
            AuthorizationDeniedException ex,
            HttpServletRequest request) {

        return buildError(
                HttpStatus.FORBIDDEN,
                "Access Denied",
                request.getRequestURI(),
                List.of()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(
            Exception ex,
            HttpServletRequest request) {

        log.error("Unhandled exception", ex);

        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Unexpected error occurred",
                request.getRequestURI(),
                List.of()
        );
    }

    private ResponseEntity<ApiError> buildError(
            HttpStatusCode status,
            String message,
            String path,
            List<String> validationErrors) {

        ApiError error = ApiError.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .error(status.toString())
                .message(message)
                .path(path)
                .validationErrors(validationErrors)
                .build();

        return ResponseEntity.status(status).body(error);
    }

    private String formatFieldError(FieldError fieldError) {
        return fieldError.getField() + " : " + fieldError.getDefaultMessage();
    }
}