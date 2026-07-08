package com.cph;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the Competitive Programming Hub backend.
 *
 * <p>Spring Data JPA's auditing infrastructure is activated via JpaConfig.
 */
@SpringBootApplication
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@EnableScheduling
@EnableRetry
public class CompetitiveProgrammingHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompetitiveProgrammingHubApplication.class, args);
    }
}
