package com.arbitrage.config;

import com.arbitrage.services.BitGetService;
import com.arbitrage.services.BybitService;
import com.arbitrage.services.MEXCService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource("classpath:application.properties")
public class ExchangeConfig {

    @Bean
    public BitGetService bitGetService() {
        return new BitGetService(apiKeyProvider.getBitgetApiKey(), apiKeyProvider.getBitgetSecretKey());
    }

    @Bean
    public BybitService bybitService() {
        return new BybitService();
    }

    @Bean
    public MEXCService mexcService() {
        return new MEXCService();
    }
}
