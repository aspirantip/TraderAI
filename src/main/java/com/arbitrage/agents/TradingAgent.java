package com.arbitrage.agents;

import com.arbitrage.models.ArbitrageOpportunity;
import com.arbitrage.models.TradeResult;
import com.arbitrage.services.BinanceService;
import com.arbitrage.services.BybitService;
import com.arbitrage.services.MEXCService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Component
public class TradingAgent {
    
    @Autowired
    private BinanceService binanceService;
    
    @Autowired
    private BybitService bybitService;
    
    @Autowired
    private MEXCService mexcService;
    
    // Комиссии бирж (для примера)
    private static final BigDecimal BINANCE_FEE = new BigDecimal("0.001"); // 0.1%
    private static final BigDecimal BYBIT_FEE = new BigDecimal("0.001");   // 0.1%
    private static final BigDecimal MEXC_FEE = new BigDecimal("0.002");    // 0.2%
    
    public TradingAgent() {}
    
    /**
     * Выполняет арбитражную сделку
     * @param opportunity Арбитражная возможность
     * @return Результат сделки
     */
    public TradeResult executeArbitrageTrade(ArbitrageOpportunity opportunity) {
        if (opportunity == null) {
            return createErrorResult("Неверная арбитражная возможность", null);
        }
        
        System.out.println("Начало выполнения арбитражной сделки: " + opportunity);
        
        TradeResult result = new TradeResult();
        result.setId(UUID.randomUUID().toString());
        result.setArbitrageOpportunityId(opportunity.getId());
        result.setBaseCurrency(opportunity.getBaseCurrency());
        result.setQuoteCurrency(opportunity.getQuoteCurrency());
        result.setIntermediateCurrency(opportunity.getIntermediateCurrency());
        result.setStartTime(LocalDateTime.now());
        result.setBuyExchange(opportunity.getBuyExchange());
        result.setSellExchange(opportunity.getSellExchange());
        result.setCrossExchange(opportunity.getCrossExchange());
        
        try {
            // Выполняем три этапа арбитражной сделки параллельно
            CompletableFuture<TradeStepResult> buyFuture = CompletableFuture.supplyAsync(() -> 
                executeBuyStep(opportunity));
            
            CompletableFuture<TradeStepResult> crossFuture = CompletableFuture.supplyAsync(() -> 
                executeCrossStep(opportunity));
            
            CompletableFuture<TradeStepResult> sellFuture = CompletableFuture.supplyAsync(() -> 
                executeSellStep(opportunity));
            
            // Ждем завершения всех этапов
            CompletableFuture.allOf(buyFuture, crossFuture, sellFuture).join();
            
            // Получаем результаты
            TradeStepResult buyResult = buyFuture.get();
            TradeStepResult crossResult = crossFuture.get();
            TradeStepResult sellResult = sellFuture.get();
            
            // Проверяем успешность всех этапов
            if (buyResult.isSuccess() && crossResult.isSuccess() && sellResult.isSuccess()) {
                // Рассчитываем итоговый результат
                return calculateFinalResult(result, buyResult, crossResult, sellResult, opportunity);
            } else {
                // Обрабатываем ошибки
                StringBuilder errorMessage = new StringBuilder();
                if (!buyResult.isSuccess()) errorMessage.append("Ошибка покупки: ").append(buyResult.getErrorMessage()).append("; ");
                if (!crossResult.isSuccess()) errorMessage.append("Ошибка кросс-обмена: ").append(crossResult.getErrorMessage()).append("; ");
                if (!sellResult.isSuccess()) errorMessage.append("Ошибка продажи: ").append(sellResult.getErrorMessage()).append("; ");
                
                return createErrorResult(errorMessage.toString(), result);
            }
        } catch (Exception e) {
            System.err.println("Ошибка при выполнении арбитражной сделки: " + e.getMessage());
            e.printStackTrace();
            return createErrorResult("Системная ошибка: " + e.getMessage(), result);
        }
    }
    
    /**
     * Выполняет этап покупки
     * @param opportunity Арбитражная возможность
     * @return Результат этапа покупки
     */
    private TradeStepResult executeBuyStep(ArbitrageOpportunity opportunity) {
        try {
            BigDecimal amount = opportunity.getVolume();
            String exchange = opportunity.getBuyExchange();
            
            boolean success;
            String orderId;
            
            switch (exchange) {
                case "Binance":
                    orderId = binanceService.placeBuyOrder("BTCUSDT", amount);
                    success = orderId != null && !orderId.isEmpty();
                    break;
                case "Bybit":
                    orderId = bybitService.placeBuyOrder("BTCUSDT", amount);
                    success = orderId != null && !orderId.isEmpty();
                    break;
                case "MEXC":
                    orderId = mexcService.placeBuyOrder("BTCUSDT", amount);
                    success = orderId != null && !orderId.isEmpty();
                    break;
                default:
                    return new TradeStepResult(false, null, "Неизвестная биржа для покупки: " + exchange);
            }
            
            if (success) {
                System.out.println("Этап покупки успешно выполнен на " + exchange + ", orderId: " + orderId);
                return new TradeStepResult(true, orderId, null);
            } else {
                return new TradeStepResult(false, null, "Не удалось разместить ордер на покупку на " + exchange);
            }
        } catch (Exception e) {
            return new TradeStepResult(false, null, "Ошибка при покупке на " + opportunity.getBuyExchange() + ": " + e.getMessage());
        }
    }
    
    /**
     * Выполняет этап кросс-обмена
     * @param opportunity Арбитражная возможность
     * @return Результат этапа кросс-обмена
     */
    private TradeStepResult executeCrossStep(ArbitrageOpportunity opportunity) {
        try {
            BigDecimal amount = opportunity.getVolume();
            String exchange = opportunity.getCrossExchange();
            
            boolean success;
            String orderId;
            
            switch (exchange) {
                case "Binance":
                    orderId = binanceService.placeSellOrder("ETHBTC", amount);
                    success = orderId != null && !orderId.isEmpty();
                    break;
                case "Bybit":
                    orderId = bybitService.placeSellOrder("ETHBTC", amount);
                    success = orderId != null && !orderId.isEmpty();
                    break;
                case "MEXC":
                    orderId = mexcService.placeSellOrder("ETHBTC", amount);
                    success = orderId != null && !orderId.isEmpty();
                    break;
                default:
                    return new TradeStepResult(false, null, "Неизвестная биржа для кросс-обмена: " + exchange);
            }
            
            if (success) {
                System.out.println("Этап кросс-обмена успешно выполнен на " + exchange + ", orderId: " + orderId);
                return new TradeStepResult(true, orderId, null);
            } else {
                return new TradeStepResult(false, null, "Не удалось разместить ордер на кросс-обмен на " + exchange);
            }
        } catch (Exception e) {
            return new TradeStepResult(false, null, "Ошибка при кросс-обмене на " + opportunity.getCrossExchange() + ": " + e.getMessage());
        }
    }
    
    /**
     * Выполняет этап продажи
     * @param opportunity Арбитражная возможность
     * @return Результат этапа продажи
     */
    private TradeStepResult executeSellStep(ArbitrageOpportunity opportunity) {
        try {
            BigDecimal amount = opportunity.getVolume();
            String exchange = opportunity.getSellExchange();
            
            boolean success;
            String orderId;
            
            switch (exchange) {
                case "Binance":
                    orderId = binanceService.placeSellOrder("ETHUSDT", amount);
                    success = orderId != null && !orderId.isEmpty();
                    break;
                case "Bybit":
                    orderId = bybitService.placeSellOrder("ETHUSDT", amount);
                    success = orderId != null && !orderId.isEmpty();
                    break;
                case "MEXC":
                    orderId = mexcService.placeSellOrder("ETHUSDT", amount);
                    success = orderId != null && !orderId.isEmpty();
                    break;
                default:
                    return new TradeStepResult(false, null, "Неизвестная биржа для продажи: " + exchange);
            }
            
            if (success) {
                System.out.println("Этап продажи успешно выполнен на " + exchange + ", orderId: " + orderId);
                return new TradeStepResult(true, orderId, null);
            } else {
                return new TradeStepResult(false, null, "Не удалось разместить ордер на продажу на " + exchange);
            }
        } catch (Exception e) {
            return new TradeStepResult(false, null, "Ошибка при продаже на " + opportunity.getSellExchange() + ": " + e.getMessage());
        }
    }
    
    /**
     * Рассчитывает итоговый результат сделки
     * @param result Базовый объект результата
     * @param buyResult Результат покупки
     * @param crossResult Результат кросс-обмена
     * @param sellResult Результат продажи
     * @param opportunity Арбитражная возможность
     * @return Итоговый результат сделки
     */
    private TradeResult calculateFinalResult(TradeResult result, TradeStepResult buyResult, 
                                           TradeStepResult crossResult, TradeStepResult sellResult, 
                                           ArbitrageOpportunity opportunity) {
        // Для упрощения примера, используем фиксированные значения
        BigDecimal buyAmount = opportunity.getVolume();
        BigDecimal crossAmount = buyAmount; // Предполагаем 1:1 обмен
        BigDecimal sellAmount = crossAmount; // Предполагаем 1:1 обмен
        
        // Рассчитываем комиссии
        BigDecimal binanceFee = buyAmount.multiply(BINANCE_FEE);
        BigDecimal bybitFee = crossAmount.multiply(BYBIT_FEE);
        BigDecimal mexcFee = sellAmount.multiply(MEXC_FEE);
        BigDecimal totalFees = binanceFee.add(bybitFee).add(mexcFee);
        
        // Рассчитываем прибыль
        BigDecimal buyCost = buyAmount.multiply(opportunity.getBuyPrice());
        BigDecimal sellRevenue = sellAmount.multiply(opportunity.getSellPrice());
        BigDecimal actualProfit = sellRevenue.subtract(buyCost).subtract(totalFees);
        
        // Заполняем результат
        result.setBuyAmount(buyAmount);
        result.setSellAmount(sellAmount);
        result.setActualProfit(actualProfit);
        result.setFees(totalFees);
        result.setEndTime(LocalDateTime.now());
        result.setStatus("SUCCESS");
        result.setErrorMessage(null);
        
        System.out.println("Арбитражная сделка успешно завершена. Прибыль: " + actualProfit);
        return result;
    }
    
    /**
     * Создает объект результата с ошибкой
     * @param errorMessage Сообщение об ошибке
     * @param partialResult Частичный результат (если есть)
     * @return Объект результата с ошибкой
     */
    private TradeResult createErrorResult(String errorMessage, TradeResult partialResult) {
        TradeResult result = partialResult != null ? partialResult : new TradeResult();
        
        if (result.getId() == null || result.getId().isEmpty()) {
            result.setId(UUID.randomUUID().toString());
        }
        
        result.setEndTime(LocalDateTime.now());
        result.setStatus("FAILED");
        result.setErrorMessage(errorMessage);
        
        System.err.println("Арбитражная сделка завершена с ошибкой: " + errorMessage);
        return result;
    }
    
    /**
     * Внутренний класс для хранения результата этапа сделки
     */
    private static class TradeStepResult {
        private boolean success;
        private String orderId;
        private String errorMessage;
        
        public TradeStepResult(boolean success, String orderId, String errorMessage) {
            this.success = success;
            this.orderId = orderId;
            this.errorMessage = errorMessage;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getOrderId() {
            return orderId;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
    }
}
