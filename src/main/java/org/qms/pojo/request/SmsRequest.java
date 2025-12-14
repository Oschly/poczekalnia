package org.qms.pojo.request;

import lombok.Data;

@Data
public class SmsRequest {
    private String phoneNumber;
    private String message;
}