package com.bloodmatch.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing
public class JpaConfig {
    // Enables JPA Auditing to automatically populate @CreatedDate and @LastModifiedDate
}
