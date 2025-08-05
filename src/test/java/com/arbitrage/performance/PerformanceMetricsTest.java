package com.arbitrage.performance;

import com.arbitrage.agents.ArbitrageAgent;
import com.arbitrage.agents.RiskAgent;
import com.arbitrage.agents.TradingAgent;
import com.arbitrage.models.ArbitrageOpportunity;
import com.arbitrage.models.TradeResult;
import com.arbitrage.services.BinanceService;
import com.arbitrage.services.BybitService;
import com.arbitrage.services.MEXCService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PerformanceMetricsTest {
    
    @Mock
    private BinanceService binanceService;
    
    @Mock
    private BybitService bybitService;
    
    @Mock
    private MEXCService mexcService;
    
    @InjectMocks
    private ArbitrageAgent arbitrageAgent;
    
    @InjectMocks
    private RiskAgent riskAgent;
    
    @InjectMocks
    private TradingAgent tradingAgent;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Внедряем mock сервисы в агенты
        arbitrageAgent.setBinanceService(binanceService);
        arbitrageAgent.setBybitService(bybitService);
        arbitrageAgent.setMexcService(mexcService);
        tradingAgent.setBinanceService(binanceService);
        tradingAgent.setBybitService(bybitService);
        tradingAgent.setMexcService(mexcService);
    }
    
    @Test
    void testArbitrageDetectionPerformance() {
        System.out.println("=== Тестирование производительности обнаружения арбитража ===");
        
        // Настраиваем mock сервисы
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        // Измеряем время выполнения
        List<Long> executionTimes = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            long startTime = System.nanoTime();
            ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
            long endTime = System.nanoTime();
            
            executionTimes.add(endTime - startTime);
            assertNotNull(opportunity);
        }
        
        // Рассчитываем метрики
        long totalTime = executionTimes.stream().mapToLong(Long::longValue).sum();
        double averageTime = totalTime / 100.0 / 1_000_000.0; // в миллисекундах
        long minTime = executionTimes.stream().mapToLong(Long::longValue).min().orElse(0) / 1_000_000; // в миллисекундах
        long maxTime = executionTimes.stream().mapToLong(Long::longValue).max().orElse(0) / 1_000_000; // в миллисекундах
        
        System.out.println("Метрики производительности обнаружения арбитража:");
        System.out.println("  Среднее время выполнения: " + String.format("%.2f", averageTime) + " мс");
        System.out.println("  Минимальное время выполнения: " + minTime + " мс");
        System.out.println("  Максимальное время выполнения: " + maxTime + " мс");
        System.out.println("  Пропускная способность: " + String.format("%.2f", 1000.0 / averageTime) + " операций/сек");
        
        // Проверяем, что среднее время выполнения приемлемо (менее 10 мс)
        assertTrue(averageTime < 10.0, "Среднее время выполнения должно быть менее 10 мс");
        assertTrue(minTime >= 0, "Минимальное время выполнения должно быть неотрицательным");
        assertTrue(maxTime < 50, "Максимальное время выполнения должно быть менее 50 мс");
    }
    
    @Test
    void testTradingExecutionPerformance() {
        System.out.println("=== Тестирование производительности выполнения сделок ===");
        
        // Настраиваем mock сервисы
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        when(binanceService.placeBuyOrder(anyString(), any(BigDecimal.class)))
            .thenReturn("ORDER_BINANCE_12345");
        when(bybitService.placeSellOrder(anyString(), any(BigDecimal.class)))
            .thenReturn("ORDER_BYBIT_67890");
        when(mexcService.placeSellOrder(anyString(), any(BigDecimal.class)))
            .thenReturn("ORDER_MEXC_54321");
        
        // Создаем тестовую арбитражную возможность
        ArbitrageOpportunity opportunity = new ArbitrageOpportunity(
            new BigDecimal("30000.00"),
            new BigDecimal("0.050000"),
            new BigDecimal("1550.00"),
            new BigDecimal("0.033333")
        );
        
        // Измеряем время выполнения
        List<Long> executionTimes = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            long startTime = System.nanoTime();
            TradeResult result = tradingAgent.executeArbitrageTrade(opportunity);
            long endTime = System.nanoTime();
            
            executionTimes.add(endTime - startTime);
            assertNotNull(result);
            assertTrue(result.isSuccess());
        }
        
        // Рассчитываем метрики
        long totalTime = executionTimes.stream().mapToLong(Long::longValue).sum();
        double averageTime = totalTime / 50.0 / 1_000_000.0; // в миллисекундах
        long minTime = executionTimes.stream().mapToLong(Long::longValue).min().orElse(0) / 1_000_000; // в миллисекундах
        long maxTime = executionTimes.stream().mapToLong(Long::longValue).max().orElse(0) / 1_000_000; // в миллисекундах
        
        System.out.println("Метрики производительности выполнения сделок:");
        System.out.println("  Среднее время выполнения: " + String.format("%.2f", averageTime) + " мс");
        System.out.println("  Минимальное время выполнения: " + minTime + " мс");
        System.out.println("  Максимальное время выполнения: " + maxTime + " мс");
        System.out.println("  Пропускная способность: " + String.format("%.2f", 1000.0 / averageTime) + " операций/сек");
        
        // Проверяем, что среднее время выполнения приемлемо (менее 50 мс)
        assertTrue(averageTime < 50.0, "Среднее время выполнения должно быть менее 50 мс");
        assertTrue(minTime >= 0, "Минимальное время выполнения должно быть неотрицательным");
        assertTrue(maxTime < 200, "Максимальное время выполнения должно быть менее 200 мс");
    }
    
    @Test
    void testSystemThroughput() {
        System.out.println("=== Тестирование пропускной способности системы ===");
        
        // Настраиваем mock сервисы
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        when(binanceService.placeBuyOrder(anyString(), any(BigDecimal.class)))
            .thenReturn("ORDER_BINANCE_12345");
        when(bybitService.placeSellOrder(anyString(), any(BigDecimal.class)))
            .thenReturn("ORDER_BYBIT_67890");
        when(mexcService.placeSellOrder(anyString(), any(BigDecimal.class)))
            .thenReturn("ORDER_MEXC_54321");
        
        // Измеряем пропускную способность полного цикла
        long startTime = System.currentTimeMillis();
        int totalOperations = 0;
        
        for (int i = 0; i < 100; i++) {
            // Обнаружение арбитража
            ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
            assertNotNull(opportunity);
            
            // Оценка рисков
            boolean riskAcceptable = riskAgent.evaluateRisk(opportunity);
            assertTrue(riskAcceptable);
            
            // Выполнение сделки
            TradeResult result = tradingAgent.executeArbitrageTrade(opportunity);
            assertNotNull(result);
            assertTrue(result.isSuccess());
            
            totalOperations++;
        }
        
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        double throughput = totalOperations / (totalTime / 1000.0);
        
        System.out.println("Метрики пропускной способности системы:");
        System.out.println("  Всего операций: " + totalOperations);
        System.out.println("  Общее время: " + totalTime + " мс");
        System.out.println("  Пропускная способность: " + String.format("%.2f", throughput) + " операций/сек");
        
        // Проверяем, что пропускная способность приемлема (более 10 операций/сек)
        assertTrue(throughput > 10.0, "Пропускная способность должна быть более 10 операций/сек");
        assertTrue(totalOperations == 100, "Все операции должны быть успешно выполнены");
    }
}
