package org.qms.api;

import com.eatthepath.pushy.apns.PushNotificationResponse;
import com.eatthepath.pushy.apns.util.SimpleApnsPushNotification;
import lombok.RequiredArgsConstructor;
import org.qms.exception.SmsApiException;
import org.qms.pojo.request.PushRequest;
import org.qms.pojo.request.SmsRequest;
import org.qms.services.PushService;
import org.qms.services.SmsService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.smsapi.api.response.SendStatusResponse;

import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/test/notifications")
public class NotificationController {

    private final SmsService smsService;
    private final PushService pushService;

    @PostMapping("/send-sms")
    public ResponseEntity<?> sendSms(@RequestBody SmsRequest request) {
        try {
            SendStatusResponse response = smsService.sendSingleSms(
                    request.getPhoneNumber(),
                    request.getMessage()
            );
            return ResponseEntity.ok(response);
        } catch (SmsApiException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/send-push")
    public ResponseEntity<?> sendPushNotification(@RequestBody PushRequest pushRequest) {
        try {
            PushNotificationResponse<SimpleApnsPushNotification> response = pushService.sendIosPush(
                    pushRequest.getDeviceToken(),
                    pushRequest.getTitle(),
                    pushRequest.getBody()
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}