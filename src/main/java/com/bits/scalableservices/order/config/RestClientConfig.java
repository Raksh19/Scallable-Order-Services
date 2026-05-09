package com.bits.scalableservices.order.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(OrderProperties.class)
public class RestClientConfig {

    @Bean
    RestClient catalogRestClient(RestClient.Builder builder, OrderProperties orderProperties) {
        return builder.baseUrl(orderProperties.baseUrl()).build();
    }
}

