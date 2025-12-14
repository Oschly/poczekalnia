package org.qms.exception;

public class ExistsException extends QmsException {
    public ExistsException(String message){
        super("exists",message);
    }
}
