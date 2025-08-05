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
public class MEXCService {
    
    private static final String API_BASE_URL = "https://api.mexc.com";
    private static final String API_KEY = System.getenv("MEXC_API_KEY");
    private static final String SECRET_KEY = System.getenv("MEXC_SECRET");
    
    private final HttpClient httpClient;
    
    public MEXCService() {
        this.httpClient = HttpClient.newHttpClient();
    }
    
    /**
     * Получает текущую цену BTC/USDT
     * @return Цена BTC/USDT или null в случае ошибки
     */
    public BigDecimal getBtcUsdtPrice() {
        try {
            String endpoint = "/api/v3/ticker/price";
            String params = "symbol=BTCUSDT";
            
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL + endpoint + "?" + params))
                .GET()
                .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                // Простой парсинг JSON для примера
                String responseBody = response.body();
                // Ищем price в ответе: {"symbol":"BTCUSDT","price":"60000.00000000"}
                int priceIndex = responseBody.indexOf("\"price\":\"");
                if (priceIndex != -1) {
                    int start = priceIndex + 9; // Длина "\"price\":\""
                    int end = responseBody.indexOf("\"", start);
                    String priceStr = responseBody.substring(start, end);
                    return new BigDecimal(priceStr);
                }
            } else {
                System.err.println("Ошибка получения цены BTC/USDT с MEXC: " + response.statusCode());
                System.err.println("Ответ: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Исключение при получении цены BTC/USDT с MEXC: " + e.getMessage());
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
            String endpoint = "/api/v3/ticker/price";
            String params = "symbol=ETHBTC";
            
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL + endpoint + "?" + params))
                .GET()
                .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                // Простой парсинг JSON для примера
                String responseBody = response.body();
                // Ищем price в ответе: {"symbol":"ETHBTC","price":"0.05000000"}
                int priceIndex = responseBody.indexOf("\"price\":\"");
                if (priceIndex != -1) {
                    int start = priceIndex + 9; // Длина "\"price\":\""
                    int end = responseBody.indexOf("\"", start);
                    String priceStr = responseBody.substring(start, end);
                    return new BigDecimal(priceStr);
                }
            } else {
                System.err.println("Ошибка получения цены ETH/BTC с MEXC: " + response.statusCode());
                System.err.println("Ответ: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Исключение при получении цены ETH/BTC с MEXC: " + e.getMessage());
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
            String endpoint = "/api/v3/ticker/price";
            String params = "symbol=ETHUSDT";
            
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL + endpoint + "?" + params))
                .GET()
                .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                // Простой парсинг JSON для примера
                String responseBody = response.body();
                // Ищем price в ответе: {"symbol":"ETHUSDT","price":"3000.00000000"}
                int priceIndex = responseBody.indexOf("\"price\":\"");
                if (priceIndex != -1) {
                    int start = priceIndex + 9; // Длина "\"price\":\""
                    int end = responseBody.indexOf("\"", start);
                    String priceStr = responseBody.substring(start, end);
                    return new BigDecimal(priceStr);
                }
            } else {
                System.err.println("Ошибка получения цены ETH/USDT с MEXC: " + response.statusCode());
                System.err.println("Ответ: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Исключение при получении цены ETH/USDT с MEXC: " + e.getMessage());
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
        return placeOrder(symbol, quantity, "BUY");
    }
    
    /**
     * Размещает ордер на продажу
     * @param symbol Торговая пара (например, "ETHBTC")
     * @param quantity Количество
     * @return ID ордера или null в случае ошибки
     */
    public String placeSellOrder(String symbol, BigDecimal quantity) {
        return placeOrder(symbol, quantity, "SELL");
    }
    
    /**
     * Размещает ордер
     * @param symbol Торговая пара
     * @param quantity Количество
     * @param side Тип ордера (BUY/SELL)
     * @return ID ордера или null в случае ошибки
     */
    private String placeOrder(String symbol, BigDecimal quantity, String side) {
        if (API_KEY == null || SECRET_KEY == null) {
            System.err.println("API ключи MEXC не настроены");
            return null;
        }
        
        try {
            String endpoint = "/api/v3/order";
            long timestamp = Instant.now().toEpochMilli();
            
            // Параметры запроса
            Map<String, String> params = new HashMap<>();
            params.put("symbol", symbol);
            params.put("side", side);
            params.put("type", "MARKET");
            params.put("quantity", quantity.toPlainString());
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
            paramsString.append("&signature=").append(signature);
            
            // Отправляем запрос
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_BASE_URL + endpoint))
                .header("X-MEXC-APIKEY", API_KEY)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(paramsString.toString()))
                .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                // Простой парсинг JSON для примера
                String responseBody = response.body();
                // Ищем orderId в ответе: {"symbol":"BTCUSDT","orderId":123456789,...}
                int orderIdIndex = responseBody.indexOf("\"orderId\":");
                if (orderIdIndex != -1) {
                    int start = orderIdIndex + 10; // Длина "\"orderId\":"
                    int end = responseBody.indexOf(",", start);
                    if (end == -1) {
                        end = responseBody.indexOf("}", start);
                    }
                    String orderIdStr = responseBody.substring(start, end).trim();
                    System.out.println("Ордер успешно размещен на MEXC: " + orderIdStr);
                    return orderIdStr;
                }
            } else {
                System.err.println("Ошибка размещения ордера на MEXC: " + response.statusCode());
                System.err.println("Ответ: " + response.body());
            }
        } catch (Exception e) {
            System.err.println("Исключение при размещении ордера на MEXC: " + e.getMessage());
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
