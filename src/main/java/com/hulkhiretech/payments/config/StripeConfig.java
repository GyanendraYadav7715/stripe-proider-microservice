package com.hulkhiretech.payments.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class StripeConfig {
    @Bean
    public RestClient stripeRestClient() {
        return  RestClient.builder().build();
    }

}
