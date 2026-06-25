package com.wellcalm.core;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
@SpringBootApplication
@EntityScan(basePackages = {"com.wellcalm.common.entity", "com.wellcalm.core.entity"})
@ComponentScan(basePackages = {"com.wellcalm.core", "com.wellcalm.common"})
@EnableJpaRepositories(basePackages = {"com.wellcalm.core.repository"})
public class CoreServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CoreServiceApplication.class, args);
    }
}
