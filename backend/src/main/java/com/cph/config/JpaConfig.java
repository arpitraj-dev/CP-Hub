package com.cph.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration class that enables JPA Auditing features (like @CreatedDate and @LastModifiedDate).
 *
 * <p>Separated from the main class to prevent slice tests from failing due to missing JPA contexts.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {}
