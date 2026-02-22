package com.cleaningservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Explicit JPA configuration.
 * EnableTransactionManagement ensures @Transactional proxies are created.
 * EnableJpaRepositories is technically auto-configured by Spring Boot but
 * made explicit here for clarity in senior-level code reviews.
 */
@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(basePackages = "com.cleaningservice.repository")
public class JpaConfig {
}
