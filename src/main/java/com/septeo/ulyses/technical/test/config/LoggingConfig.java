package com.septeo.ulyses.technical.test.config;


import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Configuration
public class LoggingConfig {

    @Bean
    public CommandLineRunner createLogDirectories() {
        return args -> {
            File logDir = new File("logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }
        };
    }
}