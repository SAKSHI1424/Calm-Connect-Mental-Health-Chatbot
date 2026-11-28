package com.example.calmconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling   // switches on @Scheduled methods (used by the weekly summary job)
public class CalmConnectApplication {

    public static void main(String[] args) {
        SpringApplication.run(CalmConnectApplication.class, args);
    }
}
