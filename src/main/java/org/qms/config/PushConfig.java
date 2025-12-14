package org.qms.config;

import com.eatthepath.pushy.apns.ApnsClient;
import com.eatthepath.pushy.apns.ApnsClientBuilder;
import com.eatthepath.pushy.apns.auth.ApnsSigningKey;
import org.conscrypt.Conscrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.Security;

@Configuration
public class PushConfig {

    private static final Logger log = LoggerFactory.getLogger(PushConfig.class);

    @Value("${push.apns.p8-path}")
    private Resource p8Resource;

    @Value("${push.apns.p8-key-id}")
    private String p8KeyId;

    @Value("${push.apns.team-id}")
    private String teamId;

    @Value("${push.apns.production:false}")
    private boolean production;

    @Bean(destroyMethod = "close")
    public ApnsClient apnsClient() throws Exception {
        try {
            Security.insertProviderAt(Conscrypt.newProvider(), 1);
            log.info("Conscrypt provider installed to enable ALPN");
        } catch (Throwable t) {
            log.info("Conscrypt not installed or failed: {}", t.getMessage());
        }

        String host = production ? ApnsClientBuilder.PRODUCTION_APNS_HOST : ApnsClientBuilder.DEVELOPMENT_APNS_HOST;
        ApnsClientBuilder builder = new ApnsClientBuilder().setApnsServer(host);

        if (p8Resource == null || !p8Resource.exists()) {
            throw new IllegalStateException("APNs .p8 resource not found: " + p8Resource);
        }
        if (teamId == null || teamId.isBlank()) {
            throw new IllegalStateException("push.apns.team-id must be set for token authentication");
        }
        if (p8KeyId == null || p8KeyId.isBlank()) {
            throw new IllegalStateException("push.apns.p8-key-id must be set for token authentication");
        }

        log.info("Loading APNs .p8 from: {} (production={})", p8Resource, production);

        byte[] p8Bytes;
        try (InputStream is = p8Resource.getInputStream()) {
            p8Bytes = is.readAllBytes();
        }

        try (ByteArrayInputStream bis = new ByteArrayInputStream(p8Bytes)) {
            ApnsSigningKey signingKey = ApnsSigningKey.loadFromInputStream(bis, teamId, p8KeyId);
            builder.setSigningKey(signingKey);
            return builder.build();
        }
    }
}
