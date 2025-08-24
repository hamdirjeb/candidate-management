package com.de.config.auditing;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableJpaAuditing
@EnableScheduling
public class MainConfiguration {

    @Bean
    public AuditorAware<Integer> auditorProvider() {
        return new JpaAuditorAwareConfig();
    }

}
