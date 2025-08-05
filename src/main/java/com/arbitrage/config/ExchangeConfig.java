package com.arbitrage.config;

import com.arbitrage.services.BinanceService;
import com.arbitrage.services.BybitService;
import com.arbitrage.services.MEXCService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@PropertySource("classpath:application.properties")
public class ExchangeConfig {

    @Bean
    public BinanceService binanceService() {
        return new BinanceService();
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
