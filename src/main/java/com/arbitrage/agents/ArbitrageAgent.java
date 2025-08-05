package com.arbitrage.agents;

import com.arbitrage.models.ArbitrageOpportunity;
import com.arbitrage.services.BitGetService;
import com.arbitrage.services.BybitService;
import com.arbitrage.services.MEXCService;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class ArbitrageAgent {
    
    @Autowired
    private BitGetService bitgetService;
    
    @Autowired
    private BybitService bybitService;
    
    @Autowired
    private MEXCService mexcService;
    
    // Минимальный порог прибыли для срабатывания арбитража (1%)
    private static final BigDecimal MIN_PROFIT_THRESHOLD = new BigDecimal("0.01");
    
    public ArbitrageAgent() {}
    
    /**
     * Проверяет наличие арбитражных возможностей между тремя биржами
     * @return Объект ArbitrageOpportunity, если найдена возможность, иначе null
     */
    public ArbitrageOpportunity checkForArbitrageOpportunity() {
        try {
            // Получаем курсы с трех бирж
            BigDecimal bitgetBtcUsdt = bitgetService.getBtcUsdtPrice();
            BigDecimal bybitEthBtc = bybitService.getEthBtcPrice();
            BigDecimal mexcEthUsdt = mexcService.getEthUsdtPrice();
            
            if (bitgetBtcUsdt == null || bybitEthBtc == null || mexcEthUsdt == null) {
                System.out.println("Не удалось получить курсы с одной или нескольких бирж");
                return null;
            }
            
            // Рассчитываем теоретическую прибыль
            // BTC/USDT * ETH/BTC * USDT/ETH = BTC/BTC (должно быть > 1 для прибыли)
            BigDecimal crossRate = bitgetBtcUsdt.multiply(bybitEthBtc).divide(mexcEthUsdt, 8, RoundingMode.HALF_UP);
            BigDecimal profitPercentage = crossRate.subtract(BigDecimal.ONE);
            
            System.out.println("Текущие курсы:");
            System.out.println("BitGet BTC/USDT: " + bitgetBtcUsdt);
            System.out.println("Bybit ETH/BTC: " + bybitEthBtc);
            System.out.println("MEXC ETH/USDT: " + mexcEthUsdt);
            System.out.println("Cross rate: " + crossRate);
            System.out.println("Profit percentage: " + profitPercentage.multiply(new BigDecimal("100")) + "%");
            
            // Проверяем, превышает ли прибыль минимальный порог
            if (profitPercentage.compareTo(MIN_PROFIT_THRESHOLD) > 0) {
                ArbitrageOpportunity opportunity = new ArbitrageOpportunity();
                opportunity.setId(UUID.randomUUID().toString());
                opportunity.setBaseCurrency("BTC");
                opportunity.setQuoteCurrency("USDT");
                opportunity.setIntermediateCurrency("ETH");
                opportunity.setBuyPrice(bitgetBtcUsdt);
                opportunity.setSellPrice(mexcEthUsdt);
                opportunity.setCrossRate(bybitEthBtc);
                opportunity.setProfitPercentage(profitPercentage);
                opportunity.setPotentialProfit(profitPercentage.multiply(new BigDecimal("100")));
                opportunity.setTimestamp(LocalDateTime.now());
                opportunity.setBuyExchange("BitGet");
                opportunity.setSellExchange("MEXC");
                opportunity.setCrossExchange("Bybit");
                opportunity.setVolume(BigDecimal.ONE); // Для примера
                
                System.out.println("Найдена арбитражная возможность: " + opportunity);
                return opportunity;
            } else {
                System.out.println("Арбитражная возможность не найдена. Прибыль ниже порога.");
                return null;
            }
        } catch (Exception e) {
            System.err.println("Ошибка при проверке арбитражных возможностей: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Рассчитывает прибыль для заданной арбитражной возможности
     * @param opportunity Арбитражная возможность
     * @return Прибыль в процентах
     */
    public BigDecimal calculateProfit(ArbitrageOpportunity opportunity) {
        if (opportunity == null) {
            return BigDecimal.ZERO;
        }
        
        // Формула расчета прибыли: (BTC/USDT * ETH/BTC / ETH/USDT) - 1
        BigDecimal crossRate = opportunity.getBuyPrice()
            .multiply(opportunity.getCrossRate())
            .divide(opportunity.getSellPrice(), 8, RoundingMode.HALF_UP);
        
        return crossRate.subtract(BigDecimal.ONE);
    }
}
