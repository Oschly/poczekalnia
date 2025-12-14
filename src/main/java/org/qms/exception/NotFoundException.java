package org.qms.exception;

public class NotFoundException extends QmsException {
    public NotFoundException(String message){
        super("not.found",message);
    }
}
