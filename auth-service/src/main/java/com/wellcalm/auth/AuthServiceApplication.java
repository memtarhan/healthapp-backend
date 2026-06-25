package com.wellcalm.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {"com.wellcalm.common.entity", "com.wellcalm.auth.entity"})
@ComponentScan(basePackages = {"com.wellcalm.auth", "com.wellcalm.common"})
@EnableJpaRepositories(basePackages = {"com.wellcalm.auth.repository"})
public class AuthServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
