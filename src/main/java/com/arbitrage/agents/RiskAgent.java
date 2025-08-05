package com.arbitrage.agents;

import com.arbitrage.models.ArbitrageOpportunity;
import com.arbitrage.models.TradeResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class RiskAgent {
    
    // Максимальный объем сделки (5% от баланса)
    private static final BigDecimal MAX_TRADE_VOLUME_PERCENT = new BigDecimal("0.05");
    
    // Стоп-лосс при убытке 2%
    private static final BigDecimal STOP_LOSS_THRESHOLD = new BigDecimal("0.02");
    
    // Текущий баланс (для примера)
    private AtomicReference<BigDecimal> currentBalance = new AtomicReference<>(new BigDecimal("10000")); // 10,000 USDT
    
    // Статистика по биржам
    private ConcurrentHashMap<String, ExchangeStats> exchangeStats = new ConcurrentHashMap<>();
    
    // Общая статистика
    private AtomicReference<BigDecimal> totalProfit = new AtomicReference<>(BigDecimal.ZERO);
    private AtomicReference<BigDecimal> totalLoss = new AtomicReference<>(BigDecimal.ZERO);
    
    public RiskAgent() {
        // Инициализация статистики для бирж
        exchangeStats.put("Binance", new ExchangeStats());
        exchangeStats.put("Bybit", new ExchangeStats());
        exchangeStats.put("MEXC", new ExchangeStats());
    }
    
    /**
     * Проверяет, разрешена ли сделка по критериям риска
     * @param opportunity Арбитражная возможность
     * @return true, если сделка разрешена, иначе false
     */
    public boolean isTradeAllowed(ArbitrageOpportunity opportunity) {
        if (opportunity == null) {
            return false;
        }
        
        // Проверка объема сделки
        if (!isVolumeWithinLimits(opportunity)) {
            System.out.println("Сделка отклонена: объем превышает лимиты");
            return false;
        }
        
        // Проверка потенциальной прибыли
        if (!isProfitSufficient(opportunity)) {
            System.out.println("Сделка отклонена: прибыль ниже порога");
            return false;
        }
        
        // Проверка состояния бирж
        if (!areExchangesStable(opportunity)) {
            System.out.println("Сделка отклонена: проблемы со стабильностью бирж");
            return false;
        }
        
        System.out.println("Сделка разрешена по всем критериям риска");
        return true;
    }
    
    /**
     * Проверяет, находится ли объем сделки в пределах лимитов
     * @param opportunity Арбитражная возможность
     * @return true, если объем в пределах лимитов
     */
    private boolean isVolumeWithinLimits(ArbitrageOpportunity opportunity) {
        BigDecimal maxAllowedVolume = currentBalance.get().multiply(MAX_TRADE_VOLUME_PERCENT);
        return opportunity.getVolume().compareTo(maxAllowedVolume) <= 0;
    }
    
    /**
     * Проверяет, достаточна ли потенциальная прибыль
     * @param opportunity Арбитражная возможность
     * @return true, если прибыль достаточна
     */
    private boolean isProfitSufficient(ArbitrageOpportunity opportunity) {
        return opportunity.getProfitPercentage().compareTo(STOP_LOSS_THRESHOLD) > 0;
    }
    
    /**
     * Проверяет стабильность бирж
     * @param opportunity Арбитражная возможность
     * @return true, если все биржи стабильны
     */
    private boolean areExchangesStable(ArbitrageOpportunity opportunity) {
        ExchangeStats binanceStats = exchangeStats.get(opportunity.getBuyExchange());
        ExchangeStats bybitStats = exchangeStats.get(opportunity.getCrossExchange());
        ExchangeStats mexcStats = exchangeStats.get(opportunity.getSellExchange());
        
        // Проверяем, что все биржи доступны
        if (binanceStats == null || bybitStats == null || mexcStats == null) {
            return false;
        }
        
        // Проверяем стабильность каждой биржи (для примера - проверяем количество ошибок)
        return binanceStats.getErrorCount() < 5 && 
               bybitStats.getErrorCount() < 5 && 
               mexcStats.getErrorCount() < 5;
    }
    
    /**
     * Обновляет статистику после завершения сделки
     * @param tradeResult Результат сделки
     */
    public void updateTradeStatistics(TradeResult tradeResult) {
        if (tradeResult == null) {
            return;
        }
        
        // Обновляем общую статистику
        if (tradeResult.getActualProfit().compareTo(BigDecimal.ZERO) >= 0) {
            totalProfit.set(totalProfit.get().add(tradeResult.getActualProfit()));
        } else {
            totalLoss.set(totalLoss.get().add(tradeResult.getActualProfit().abs()));
        }
        
        // Обновляем статистику по биржам
        updateExchangeStats(tradeResult.getBuyExchange(), tradeResult.getActualProfit());
        updateExchangeStats(tradeResult.getSellExchange(), tradeResult.getActualProfit());
        updateExchangeStats(tradeResult.getCrossExchange(), tradeResult.getActualProfit());
        
        System.out.println("Статистика обновлена. Общая прибыль: " + totalProfit.get() + 
                          ", Общий убыток: " + totalLoss.get());
    }
    
    /**
     * Обновляет статистику по конкретной бирже
     * @param exchangeName Название биржи
     * @param profit Прибыль/убыток
     */
    private void updateExchangeStats(String exchangeName, BigDecimal profit) {
        ExchangeStats stats = exchangeStats.get(exchangeName);
        if (stats != null) {
            stats.incrementTradeCount();
            if (profit.compareTo(BigDecimal.ZERO) >= 0) {
                stats.addProfit(profit);
            } else {
                stats.addLoss(profit.abs());
            }
        }
    }
    
    /**
     * Проверяет, нужно ли остановить торговлю из-за превышения лимитов убытков
     * @return true, если нужно остановить торговлю
     */
    public boolean shouldStopTrading() {
        BigDecimal totalLossValue = totalLoss.get();
        BigDecimal balance = currentBalance.get();
        
        // Останавливаем торговлю, если убытки превышают 10% от баланса
        return totalLossValue.compareTo(balance.multiply(new BigDecimal("0.10"))) > 0;
    }
    
    /**
     * Получает текущий баланс
     * @return Текущий баланс
     */
    public BigDecimal getCurrentBalance() {
        return currentBalance.get();
    }
    
    /**
     * Устанавливает новый баланс
     * @param balance Новый баланс
     */
    public void setCurrentBalance(BigDecimal balance) {
        this.currentBalance.set(balance);
    }
    
    /**
     * Получает общую прибыль
     * @return Общая прибыль
     */
    public BigDecimal getTotalProfit() {
        return totalProfit.get();
    }
    
    /**
     * Получает общий убыток
     * @return Общий убыток
     */
    public BigDecimal getTotalLoss() {
        return totalLoss.get();
    }
    
    /**
     * Внутренний класс для хранения статистики по бирже
     */
    private static class ExchangeStats {
        private AtomicReference<Integer> tradeCount = new AtomicReference<>(0);
        private AtomicReference<Integer> errorCount = new AtomicReference<>(0);
        private AtomicReference<BigDecimal> totalProfit = new AtomicReference<>(BigDecimal.ZERO);
        private AtomicReference<BigDecimal> totalLoss = new AtomicReference<>(BigDecimal.ZERO);
        
        public void incrementTradeCount() {
            tradeCount.set(tradeCount.get() + 1);
        }
        
        public void incrementErrorCount() {
            errorCount.set(errorCount.get() + 1);
        }
        
        public void addProfit(BigDecimal profit) {
            totalProfit.set(totalProfit.get().add(profit));
        }
        
        public void addLoss(BigDecimal loss) {
            totalLoss.set(totalLoss.get().add(loss));
        }
        
        public int getTradeCount() {
            return tradeCount.get();
        }
        
        public int getErrorCount() {
            return errorCount.get();
        }
        
        public BigDecimal getTotalProfit() {
            return totalProfit.get();
        }
        
        public BigDecimal getTotalLoss() {
            return totalLoss.get();
        }
    }
}
