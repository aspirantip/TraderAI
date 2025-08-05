package com.arbitrage.services;

import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
public class BybitService {
    
    private static final String API_BASE_URL = "https://api.bybit.com";
    private static final String API_KEY = System.getenv("BYBIT_API_KEY");
    private static final String SECRET_KEY = System.getenv("BYBIT_SECRET");
    
    private final HttpClient httpClient;
    
    public BybitService() {
        this.httpClient = HttpClient.newHttpClient();
    }
    
    /**
     * Получает текущую цену BTC/USDT
     * @return Цена BTC/USDT или null в случае ошибки
     */
    public BigDecimal getBtcUsdtPrice() {
        try {
            String endpoint = "/v5/market/tickers";
            String params = "category=spot&symbol=BTCUSDT";
            
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL + endpoint + "?" + params))
                .GET()
                .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                // Простой парсинг JSON для примера
                String responseBody = response.body();
                // Ищем lastPrice в ответе
                int priceIndex = responseBody.indexOf("\"lastPrice\":\"");
                if (priceIndex != -1) {
                    int start = priceIndex + 13; // Длина "\"lastPrice\":\""
                    int end = responseBody.indexOf("\"", start);
                    String priceStr = responseBody.substring(start, end);
                    return new BigDecimal(priceStr);
                }
            } else {
                System.err.println("Ошибка получения цены BTC/USDT с Bybit: " + response.statusCode());
                System.err.println("Ответ: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Исключение при получении цены BTC/USDT с Bybit: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Получает текущую цену ETH/BTC
     * @return Цена ETH/BTC или null в случае ошибки
     */
    public BigDecimal getEthBtcPrice() {
        try {
            String endpoint = "/v5/market/tickers";
            String params = "category=spot&symbol=ETHBTC";
            
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL + endpoint + "?" + params))
                .GET()
                .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                // Простой парсинг JSON для примера
                String responseBody = response.body();
                // Ищем lastPrice в ответе
                int priceIndex = responseBody.indexOf("\"lastPrice\":\"");
                if (priceIndex != -1) {
                    int start = priceIndex + 13; // Длина "\"lastPrice\":\""
                    int end = responseBody.indexOf("\"", start);
                    String priceStr = responseBody.substring(start, end);
                    return new BigDecimal(priceStr);
                }
            } else {
                System.err.println("Ошибка получения цены ETH/BTC с Bybit: " + response.statusCode());
                System.err.println("Ответ: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Исключение при получении цены ETH/BTC с Bybit: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Получает текущую цену ETH/USDT
     * @return Цена ETH/USDT или null в случае ошибки
     */
    public BigDecimal getEthUsdtPrice() {
        try {
            String endpoint = "/v5/market/tickers";
            String params = "category=spot&symbol=ETHUSDT";
            
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL + endpoint + "?" + params))
                .GET()
                .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                // Простой парсинг JSON для примера
                String responseBody = response.body();
                // Ищем lastPrice в ответе
                int priceIndex = responseBody.indexOf("\"lastPrice\":\"");
                if (priceIndex != -1) {
                    int start = priceIndex + 13; // Длина "\"lastPrice\":\""
                    int end = responseBody.indexOf("\"", start);
                    String priceStr = responseBody.substring(start, end);
                    return new BigDecimal(priceStr);
                }
            } else {
                System.err.println("Ошибка получения цены ETH/USDT с Bybit: " + response.statusCode());
                System.err.println("Ответ: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Исключение при получении цены ETH/USDT с Bybit: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Размещает ордер на покупку
     * @param symbol Торговая пара (например, "BTCUSDT")
     * @param quantity Количество
     * @return ID ордера или null в случае ошибки
     */
    public String placeBuyOrder(String symbol, BigDecimal quantity) {
        return placeOrder(symbol, quantity, "Buy");
    }
    
    /**
     * Размещает ордер на продажу
     * @param symbol Торговая пара (например, "ETHBTC")
     * @param quantity Количество
     * @return ID ордера или null в случае ошибки
     */
    public String placeSellOrder(String symbol, BigDecimal quantity) {
        return placeOrder(symbol, quantity, "Sell");
    }
    
    /**
     * Размещает ордер
     * @param symbol Торговая пара
     * @param quantity Количество
     * @param side Тип ордера (Buy/Sell)
     * @return ID ордера или null в случае ошибки
     */
    private String placeOrder(String symbol, BigDecimal quantity, String side) {
        if (API_KEY == null || SECRET_KEY == null) {
            System.err.println("API ключи Bybit не настроены");
            return null;
        }
        
        try {
            String endpoint = "/v5/order/create";
            long timestamp = Instant.now().toEpochMilli();
            
            // Параметры запроса
            Map<String, String> params = new HashMap<>();
            params.put("category", "spot");
            params.put("symbol", symbol);
            params.put("side", side);
            params.put("orderType", "Market");
            params.put("qty", quantity.toPlainString());
            params.put("timestamp", String.valueOf(timestamp));
            
            // Создаем строку параметров
            StringBuilder paramsString = new StringBuilder();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (paramsString.length() > 0) {
                    paramsString.append("&");
                }
                paramsString.append(entry.getKey()).append("=").append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
            }
            
            // Создаем подпись
            String signature = generateSignature(paramsString.toString());
            
            // Отправляем запрос
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL + endpoint))
                .header("X-BAPI-API-KEY", API_KEY)
                .header("X-BAPI-TIMESTAMP", String.valueOf(timestamp))
                .header("X-BAPI-SIGN", signature)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"category\":\"spot\",\"symbol\":\"" + symbol + "\",\"side\":\"" + side + "\",\"orderType\":\"Market\",\"qty\":\"" + quantity.toPlainString() + "\",\"timestamp\":" + timestamp + "}"))
                .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                // Простой парсинг JSON для примера
                String responseBody = response.body();
                // Ищем orderId в ответе
                int orderIdIndex = responseBody.indexOf("\"orderId\":\"");
                if (orderIdIndex != -1) {
                    int start = orderIdIndex + 12; // Длина "\"orderId\":\""
                    int end = responseBody.indexOf("\"", start);
                    String orderIdStr = responseBody.substring(start, end);
                    System.out.println("Ордер успешно размещен на Bybit: " + orderIdStr);
                    return orderIdStr;
                }
            } else {
                System.err.println("Ошибка размещения ордера на Bybit: " + response.statusCode());
                System.err.println("Ответ: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Исключение при размещении ордера на Bybit: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Генерирует подпись для запроса к API
     * @param data Данные для подписи
     * @return Подпись
     */
    private String generateSignature(String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKeySpec = new SecretKeySpec(SECRET_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] hmacBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hmacBytes);
    }
}
