// java
package org.qms.services;

import com.eatthepath.pushy.apns.ApnsClient;
import com.eatthepath.pushy.apns.util.SimpleApnsPushNotification;
import com.eatthepath.pushy.apns.util.SimpleApnsPayloadBuilder;
import com.eatthepath.pushy.apns.PushNotificationResponse;
import lombok.RequiredArgsConstructor;
import org.qms.exception.PushApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Future;

@Service
@RequiredArgsConstructor
public class PushService {

    private final ApnsClient apnsClient;

    @Value("${push.apns.bundle-id}")
    private String bundleId;

    public PushNotificationResponse<SimpleApnsPushNotification> sendIosPush(String deviceToken, String title, String body) throws PushApiException {
        try {
            SimpleApnsPayloadBuilder payloadBuilder = new SimpleApnsPayloadBuilder();
            payloadBuilder.setAlertTitle(title);
            payloadBuilder.setAlertBody(body);
            payloadBuilder.setSound("default");

            String payload = payloadBuilder.build();
            SimpleApnsPushNotification notification = new SimpleApnsPushNotification(deviceToken, bundleId, payload);

            Future<PushNotificationResponse<SimpleApnsPushNotification>> sendFuture = apnsClient.sendNotification(notification);
            PushNotificationResponse<SimpleApnsPushNotification> response = sendFuture.get(5, TimeUnit.SECONDS);

            if (!response.isAccepted()) {
                String extra = response.getTokenInvalidationTimestamp()
                        .map(ts -> " (invalidated at " + DateTimeFormatter.ISO_INSTANT.format(ts) + ")")
                        .orElse("");
                String reason = response.getRejectionReason();
                throw new PushApiException("APNs rejected notification: " + reason + extra);
            }

            return response;
        } catch (PushApiException e) {
            throw e;
        } catch (Exception e) {
            throw new PushApiException("Failed to send iOS push: " + e.getMessage());
        }
    }
}
