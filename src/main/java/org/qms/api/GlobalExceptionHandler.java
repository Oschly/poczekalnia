package org.qms.api;

import org.qms.exception.*;
import org.qms.pojo.response.ErrorStatus;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({
            NoEntriesException.class,
            NotFoundException.class
    })
    public ResponseEntity<ErrorStatus> handleNotFoundException(QmsException exception){
        ErrorStatus errorStatus = ErrorStatus.builder()
                .code(exception.getErrorCode())
                .message(exception.getMessage())
                .build();
        return new ResponseEntity<>(errorStatus, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler({ExistsException.class})
    public ResponseEntity<ErrorStatus> handleExistsException(QmsException exception){
        ErrorStatus errorStatus = ErrorStatus.builder()
                .code(exception.getErrorCode())
                .message(exception.getMessage())
                .build();
        return new ResponseEntity<>(errorStatus, HttpStatus.CONFLICT);
    }

    @ExceptionHandler({ConversionErrorException.class})
    public ResponseEntity<ErrorStatus> handleConversionErrorException(QmsException exception){
        ErrorStatus errorStatus = ErrorStatus.builder()
                .code(exception.getErrorCode())
                .message(exception.getMessage())
                .build();
        return new ResponseEntity<>(errorStatus, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ResponseEntity<ErrorStatus> validationException(MethodArgumentNotValidException exception){
        List<String> errors = exception.getBindingResult().getFieldErrors()
                .stream().map(FieldError::getDefaultMessage).toList();

        ErrorStatus errorStatus = ErrorStatus.builder()
                .code(exception.getStatusCode().toString())
                .message("Validation failed. Errors below.")
                .errors(errors)
                .build();
        return new ResponseEntity<>(errorStatus, HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @ExceptionHandler({SmsApiException.class})
    public ResponseEntity<ErrorStatus> handleSmsApiException(QmsException exception){
        ErrorStatus errorStatus = ErrorStatus.builder()
                .code(exception.getErrorCode())
                .message(exception.getMessage())
                .build();
        return new ResponseEntity<>(errorStatus, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler({NotificationsDisabledException.class})
    public ResponseEntity<ErrorStatus> handleNotificationsDisabledException(QmsException exception){
        ErrorStatus errorStatus = ErrorStatus.builder()
                .code(exception.getErrorCode())
                .message(exception.getMessage())
                .build();
        return new ResponseEntity<>(errorStatus, HttpStatus.CONFLICT);
    }
}