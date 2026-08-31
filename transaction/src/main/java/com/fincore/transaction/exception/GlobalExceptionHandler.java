package com.fincore.transaction.exception;

import com.fincore.transaction.dto.ErrorResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ErrorResponseDto> buildErrorResponseDto(HttpStatus errorCode, String errorMessage, String apiPath){

        ErrorResponseDto responseDto=new ErrorResponseDto(
                LocalDateTime.now(),
                errorCode.value(),
                errorCode.getReasonPhrase(),
                errorMessage,
                apiPath
        );
        return new ResponseEntity<>(responseDto, errorCode);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceNotFoundEx(ResourceNotFoundException exception, HttpServletRequest request){
        return buildErrorResponseDto(HttpStatus.NOT_FOUND, exception.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ErrorResponseDto> handleInsufficientBalanceEx(InsufficientBalanceException exception, HttpServletRequest request){
        return buildErrorResponseDto(HttpStatus.BAD_REQUEST, exception.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(TransactionLimitExceededException.class)
    public ResponseEntity<ErrorResponseDto> handleTransactionLimitExceededEx(TransactionLimitExceededException exception, HttpServletRequest request){
        return buildErrorResponseDto(HttpStatus.BAD_REQUEST, exception.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidationException(MethodArgumentNotValidException exception, HttpServletRequest request){
        String message= exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error->
                        error.getField()+ ":" +
                        error.getDefaultMessage()
                ).collect(Collectors.joining(", "));

        return buildErrorResponseDto(HttpStatus.BAD_REQUEST, message, request.getRequestURI());

    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponseDto> handleIllegalArgumentEx(
            IllegalArgumentException exception,
            HttpServletRequest request) {

        return buildErrorResponseDto(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                request.getRequestURI()
        );
    }

    @ExceptionHandler(TransactionProcessingException.class)
    public ResponseEntity<ErrorResponseDto> handleTransactionProcessingEx(
            TransactionProcessingException exception,
            HttpServletRequest request) {

        return buildErrorResponseDto(
                HttpStatus.INTERNAL_SERVER_ERROR,
                exception.getMessage(),
                request.getRequestURI()
        );
    }

    @ExceptionHandler(AccountNotActiveException.class)
    public ResponseEntity<ErrorResponseDto> handleAccountNotActiveEx(AccountNotActiveException exception, HttpServletRequest request){
        return buildErrorResponseDto(HttpStatus.BAD_REQUEST, exception.getMessage(), request.getRequestURI());
    }

}
