package com.bits.scalableservices.order.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "catalog.service")
public record OrderProperties(String baseUrl) {
}

