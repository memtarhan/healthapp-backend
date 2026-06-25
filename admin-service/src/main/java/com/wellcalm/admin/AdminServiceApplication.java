package com.wellcalm.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {"com.wellcalm.common.entity"})
@ComponentScan(basePackages = {"com.wellcalm.admin", "com.wellcalm.common"})
@EnableJpaRepositories(basePackages = {"com.wellcalm.admin.repository"})
public class AdminServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdminServiceApplication.class, args);
    }
}
