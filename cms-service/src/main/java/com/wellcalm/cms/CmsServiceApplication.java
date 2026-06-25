package com.wellcalm.cms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = {"com.wellcalm.cms.entity"})
@ComponentScan(basePackages = {"com.wellcalm.cms", "com.wellcalm.common"})
@EnableJpaRepositories(basePackages = {"com.wellcalm.cms.repository"})
public class CmsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CmsServiceApplication.class, args);
    }
}
