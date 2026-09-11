package com.fincore.loans.exception;

import com.fincore.loans.dto.ErrorResponseDto;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mirrors the handlers in the accounts and transaction services so the loans API
 * reports failures the same way the rest of FinCore does.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        Map<String, String> validationErrors = new HashMap<>();
        List<ObjectError> validationErrorList = ex.getBindingResult().getAllErrors();

        validationErrorList.forEach((error) -> {
            String field = ((FieldError) error).getField();
            String validationMsg = error.getDefaultMessage();
            validationErrors.put(field, validationMsg);
        });

        return new ResponseEntity<>(validationErrors, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceNotFoundException(
            ResourceNotFoundException exception, WebRequest webRequest) {

        return build(webRequest, HttpStatus.NOT_FOUND, exception);
    }

    /**
     * Declared ahead of the IllegalStateException handler it extends, so an illegal
     * lifecycle move reports as a conflict rather than a generic one.
     */
    @ExceptionHandler(InvalidLoanStatusTransitionException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidLoanStatusTransition(
            InvalidLoanStatusTransitionException exception, WebRequest webRequest) {

        return build(webRequest, HttpStatus.CONFLICT, exception);
    }

    /** Business preconditions: inactive account, already-paid installment, and so on. */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalStateException(
            IllegalStateException exception, WebRequest webRequest) {

        return build(webRequest, HttpStatus.CONFLICT, exception);
    }

    /** Rejected inputs that bean validation cannot express, such as an overpayment. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalArgumentException(
            IllegalArgumentException exception, WebRequest webRequest) {

        return build(webRequest, HttpStatus.BAD_REQUEST, exception);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGlobalException(
            Exception exception, WebRequest webRequest) {

        return build(webRequest, HttpStatus.INTERNAL_SERVER_ERROR, exception);
    }

    private ResponseEntity<ErrorResponseDto> build(WebRequest webRequest,
                                                   HttpStatus status,
                                                   Exception exception) {
        ErrorResponseDto body = new ErrorResponseDto(
                webRequest.getDescription(false),
                status,
                exception.getMessage(),
                LocalDateTime.now()
        );

        return new ResponseEntity<>(body, status);
    }
}
