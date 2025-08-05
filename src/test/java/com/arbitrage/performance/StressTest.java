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

class StressTest {
    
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
    void testHighLoadArbitrageDetection() throws InterruptedException, ExecutionException {
        System.out.println("=== Стресс-тестирование обнаружения арбитража под высокой нагрузкой ===");
        
        // Настраиваем mock сервисы
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        // Создаем пул потоков с высокой нагрузкой
        ExecutorService executor = Executors.newFixedThreadPool(20);
        List<Future<ArbitrageOpportunity>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);
        
        // Запускаем 1000 задач обнаружения арбитража
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 1000; i++) {
            Future<ArbitrageOpportunity> future = executor.submit(() -> {
                try {
                    return arbitrageAgent.calculateArbitrageOpportunity();
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    return null;
                }
            });
            futures.add(future);
        }
        
        // Собираем результаты
        for (Future<ArbitrageOpportunity> future : futures) {
            ArbitrageOpportunity opportunity = future.get(10, TimeUnit.SECONDS);
            if (opportunity != null) {
                successCount.incrementAndGet();
            }
        }
        
        long endTime = System.currentTimeMillis();
        executor.shutdown();
        
        System.out.println("Выполнено 1000 задач обнаружения арбитража под высокой нагрузкой");
        System.out.println("Успешно: " + successCount.get());
        System.out.println("Ошибок: " + errorCount.get());
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс");
        System.out.println("Среднее время на задачу: " + (endTime - startTime) / 1000.0 + " мс");
        System.out.println("Пропускная способность: " + (1000.0 / ((endTime - startTime) / 1000.0)) + " задач/сек");
        
        // Проверяем результаты
        assertEquals(1000, successCount.get() + errorCount.get());
        assertEquals(0, errorCount.get());
        assertTrue((endTime - startTime) < 30000, "Все задачи должны выполниться менее чем за 30 секунд");
    }
    
    @Test
    void testMemoryLeakDetection() throws InterruptedException {
        System.out.println("=== Тестирование на утечки памяти ===");
        
        // Настраиваем mock сервисы
        when(binanceService.getBtcUsdtPrice()).thenReturn(new BigDecimal("30000.00"));
        when(bybitService.getEthBtcPrice()).thenReturn(new BigDecimal("0.050000"));
        when(mexcService.getEthUsdtPrice()).thenReturn(new BigDecimal("1550.00"));
        
        // Запоминаем начальное использование памяти
        Runtime runtime = Runtime.getRuntime();
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();
        System.out.println("Начальное использование памяти: " + initialMemory / (1024 * 1024) + " MB");
        
        // Выполняем множество операций обнаружения арбитража
        for (int i = 0; i < 10000; i++) {
            ArbitrageOpportunity opportunity = arbitrageAgent.calculateArbitrageOpportunity();
            assertNotNull(opportunity);
            
            // Периодически вызываем сборщик мусора для чистоты эксперимента
            if (i % 1000 == 0) {
                System.gc();
                Thread.sleep(10);
            }
        }
        
        // Вызываем сборщик мусора и измеряем финальное использование памяти
        System.gc();
        Thread.sleep(100);
        long finalMemory = runtime.totalMemory() - runtime.freeMemory();
        System.out.println("Финальное использование памяти: " + finalMemory / (1024 * 1024) + " MB");
        System.out.println("Использовано памяти: " + (finalMemory - initialMemory) / (1024 * 1024) + " MB");
        
        // Проверяем, что использование памяти не превышает разумных пределов (менее 50 MB)
        assertTrue((finalMemory - initialMemory) < 50 * 1024 * 1024, 
                  "Использование памяти не должно превышать 50 MB после 10000 операций");
        
        System.out.println("Утечки памяти не обнаружены");
    }
    
    @Test
    void testConcurrentTradingUnderStress() throws InterruptedException, ExecutionException, TimeoutException {
        System.out.println("=== Стресс-тестирование параллельного выполнения сделок ===");
        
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
        
        // Создаем пул потоков с высокой нагрузкой
        ExecutorService executor = Executors.newFixedThreadPool(15);
        List<Future<TradeResult>> futures = new ArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);
        
        // Запускаем 500 параллельных задач выполнения сделок
        long startTime = System.currentTimeMillis();
        for (int i = 0; i < 500; i++) {
            Future<TradeResult> future = executor.submit(() -> {
                try {
                    return tradingAgent.executeArbitrageTrade(opportunity);
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    return null;
                }
            });
            futures.add(future);
        }
        
        // Собираем результаты с таймаутом
        for (Future<TradeResult> future : futures) {
            try {
                TradeResult result = future.get(30, TimeUnit.SECONDS);
                if (result != null && result.isSuccess()) {
                    successCount.incrementAndGet();
                } else {
                    errorCount.incrementAndGet();
                }
            } catch (TimeoutException e) {
                errorCount.incrementAndGet();
                future.cancel(true);
            }
        }
        
        long endTime = System.currentTimeMillis();
        executor.shutdown();
        
        System.out.println("Выполнено 500 параллельных задач выполнения сделок под нагрузкой");
        System.out.println("Успешно: " + successCount.get());
        System.out.println("Ошибок: " + errorCount.get());
        System.out.println("Время выполнения: " + (endTime - startTime) + " мс");
        System.out.println("Среднее время на задачу: " + (endTime - startTime) / 500.0 + " мс");
        System.out.println("Пропускная способность: " + (500.0 / ((endTime - startTime) / 1000.0)) + " задач/сек");
        
        // Проверяем результаты
        assertEquals(500, successCount.get() + errorCount.get());
        assertEquals(0, errorCount.get());
        assertTrue((endTime - startTime) < 60000, "Все задачи должны выполниться менее чем за 60 секунд");
    }
}
