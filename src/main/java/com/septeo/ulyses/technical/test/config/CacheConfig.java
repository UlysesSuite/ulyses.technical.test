package com.septeo.ulyses.technical.test.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties
public class CacheConfig {

    @Bean
    @ConfigurationProperties(prefix = "cache")
    public CacheProperties cacheProperties() {
        return new CacheProperties();
    }

    public static class CacheProperties {
        private long brandExpirationSeconds = 300; // Default 5 minutes

        public long getBrandExpirationSeconds() {
            return brandExpirationSeconds;
        }

        public void setBrandExpirationSeconds(long brandExpirationSeconds) {
            this.brandExpirationSeconds = brandExpirationSeconds;
        }
    }
}