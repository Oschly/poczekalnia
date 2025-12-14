package org.qms.exception;

import lombok.Getter;

@Getter
public class QmsException extends RuntimeException{
    private final String errorCode;
    private final String message;

    public QmsException(String errorCode, String message){
        super(message);
        this.errorCode = errorCode;
        this.message = message;
    }
}
