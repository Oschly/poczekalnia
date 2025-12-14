package org.qms.exception;

public class NoEntriesException extends QmsException {
    public NoEntriesException(String message){
        super("no.entries",message);
    }
}
