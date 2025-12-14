package org.qms.services;

import lombok.RequiredArgsConstructor;
import org.qms.exception.SmsApiException;
import org.springframework.stereotype.Service;
import pl.smsapi.api.SmsFactory;
import pl.smsapi.api.response.SendStatusResponse;
import pl.smsapi.exception.SmsapiException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SmsService {

    private final SmsFactory smsFactory;
    // Send a single sms to a specified phone number
    public SendStatusResponse sendSingleSms(String to, String message) throws SmsApiException {
        try {
            return smsFactory.actionSend()
                    .setTo(to)
                    .setText(message)
                    .execute();
        } catch (SmsapiException e) {
            throw new SmsApiException("SMS API error: " + e.getMessage());
        }
    }

    // Send sms to multiple phone numbers
    public SendStatusResponse sendBulkSms(List<String> recipients, String message) throws SmsapiException {
        return smsFactory.actionSend()
                .setTo(recipients.toArray(String[]::new))
                .setText(message)
                .execute();
    }
}