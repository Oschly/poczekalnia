package org.qms.exception;

public class NotificationsDisabledException extends QmsException {
    public NotificationsDisabledException(String message){
        super("notifications.disabled",message);
    }
}
