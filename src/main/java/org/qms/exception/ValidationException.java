package org.qms.exception;

public class ValidationException extends QmsException {
    public ValidationException(String message){
        super("validation_error", message);
    }
}

