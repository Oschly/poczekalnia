package org.qms.exception;

public class ConversionErrorException extends QmsException {
    public ConversionErrorException(String message) {
        super("conversion.error", message);
    }
}
