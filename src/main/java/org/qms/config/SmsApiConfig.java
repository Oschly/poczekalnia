package org.qms.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.smsapi.OAuthClient;
import pl.smsapi.api.SmsFactory;
import pl.smsapi.exception.ClientException;

@Configuration
public class SmsApiConfig {

    @Value("${smsapi.access.token}")
    private String accessToken;

    @Bean
    public OAuthClient smsApiClient() throws ClientException {
        return new OAuthClient(accessToken);
    }

    @Bean
    public SmsFactory smsFactory(OAuthClient client) {
        return new SmsFactory(client);
    }
}