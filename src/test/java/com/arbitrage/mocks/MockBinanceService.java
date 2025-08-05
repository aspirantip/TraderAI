package com.arbitrage.mocks;

import com.arbitrage.services.BinanceService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class MockBinanceService extends BinanceService {
    
    private BigDecimal mockBtcUsdtPrice = new BigDecimal("30000.0");
    private BigDecimal mockEthBtcPrice = new BigDecimal("0.05");
    private BigDecimal mockEthUsdtPrice = new BigDecimal("1500.0");
    
    @Override
    public BigDecimal getBtcUsdtPrice() {
        return mockBtcUsdtPrice;
    }
    
    @Override
    public BigDecimal getEthBtcPrice() {
        return mockEthBtcPrice;
    }
    
    @Override
    public BigDecimal getEthUsdtPrice() {
        return mockEthUsdtPrice;
    }
    
    @Override
    public String placeBuyOrder(String symbol, BigDecimal quantity) {
        // Имитируем успешное размещение ордера
        return "MOCK_BINANCE_BUY_" + System.currentTimeMillis();
    }
    
    @Override
    public String placeSellOrder(String symbol, BigDecimal quantity) {
        // Имитируем успешное размещение ордера
        return "MOCK_BINANCE_SELL_" + System.currentTimeMillis();
    }
    
    // Методы для настройки mock данных
    public void setMockBtcUsdtPrice(BigDecimal price) {
        this.mockBtcUsdtPrice = price;
    }
    
    public void setMockEthBtcPrice(BigDecimal price) {
        this.mockEthBtcPrice = price;
    }
    
    public void setMockEthUsdtPrice(BigDecimal price) {
        this.mockEthUsdtPrice = price;
    }
}
