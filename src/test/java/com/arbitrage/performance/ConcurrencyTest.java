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
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConcurrencyTest {
    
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
    void testConcurrentArbitrageDetection() throws InterruptedException, ExecutionException {
        System.out.println("=== Тестирование параллельного обнаружения арбитража ===");
        
        // Настраиваем mock сервисы
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        // Создаем пул потоков
        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<Future<ArbitrageOpportunity>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);
        
        // Запускаем 100 параллельных задач обнаружения арбитража
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 100; i++) {
            Future<ArbitrageOpportunity> future = executor.submit(() -> {
                try {
                    return arbitrageAgent.calculateArbitrageOpportunity();
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    System.err.println("Ошибка в потоке: " + e.getMessage());
                    return null;
                }
            });
            futures.add(future);
        }
        
        // Собираем результаты
        for (Future<ArbitrageOpportunity> future : futures) {
            ArbitrageOpportunity opportunity = future.get();
            if (opportunity != null) {
                successCount.incrementAndGet();
                assertTrue(opportunity.getProfitability().compareTo(BigDecimal.ZERO) > 0);
            }
        }
        
        long endTime = System.currentTimeMillis();
        executor.shutdown();
        
        System.out.println("Выполнено 100 параллельных задач обнаружения арбитража");
        System.out.println("Успешно: " + successCount.get());
        System.out.println("Ошибок: " + errorCount.get());
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс");
        System.out.println("Среднее время на задачу: " + (endTime - startTime) / 100.0 + " мс");
        
        // Проверяем результаты
        assertEquals(100, successCount.get() + errorCount.get());
        assertEquals(0, errorCount.get());
        assertTrue((endTime - startTime) < 5000, "Все задачи должны выполниться менее чем за 5 секунд");
    }
    
    @Test
    void testConcurrentTradingExecution() throws InterruptedException, ExecutionException {
        System.out.println("=== Тестирование параллельного выполнения сделок ===");
        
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
        
        // Создаем пул потоков
        ExecutorService executor = Executors.newFixedThreadPool(5);
        List<Future<TradeResult>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);
        
        // Создаем тестовую арбитражную возможность
        ArbitrageOpportunity opportunity = new ArbitrageOpportunity(
            new BigDecimal("30000.00"),
            new BigDecimal("0.050000"),
            new BigDecimal("1550.00"),
            new BigDecimal("0.033333")
        );
        
        // Запускаем 50 параллельных задач выполнения сделок
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 50; i++) {
            Future<TradeResult> future = executor.submit(() -> {
                try {
                    return tradingAgent.executeArbitrageTrade(opportunity);
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    System.err.println("Ошибка в потоке: " + e.getMessage());
                    return null;
                }
            });
            futures.add(future);
        }
        
        // Собираем результаты
        for (Future<TradeResult> future : futures) {
            TradeResult result = future.get();
            if (result != null && result.isSuccess()) {
                successCount.incrementAndGet();
                assertNotNull(result.getBinanceOrderId());
                assertNotNull(result.getBybitOrderId());
                assertNotNull(result.getMexcOrderId());
            } else if (result != null) {
                errorCount.incrementAndGet();
            }
        }
        
        long endTime = System.currentTimeMillis();
        executor.shutdown();
        
        System.out.println("Выполнено 50 параллельных задач выполнения сделок");
        System.out.println("Успешно: " + successCount.get());
        System.out.println("Ошибок: " + errorCount.get());
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс");
        System.out.println("Среднее время на задачу: " + (endTime - startTime) / 50.0 + " мс");
        
        // Проверяем результаты
        assertEquals(50, successCount.get() + errorCount.get());
        assertEquals(0, errorCount.get());
        assertTrue((endTime - startTime) < 10000, "Все задачи должны выполниться менее чем за 10 секунд");
    }
}
