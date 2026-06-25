package com.wellcalm.payment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "paytr")
public class PayTRConfig {
    private String merchantId;
    private String merchantKey;
    private String merchantSalt;
    private boolean testMode;
    private String apiUrl;
}
