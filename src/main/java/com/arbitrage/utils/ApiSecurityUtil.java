package com.arbitrage.utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class ApiSecurityUtil {
    
    private static final String HMAC_SHA256_ALGORITHM = "HmacSHA256";
    
    /**
     * Генерирует HMAC SHA256 подпись для API запросов
     * 
     * @param data Данные для подписи
     * @param secret Секретный ключ
     * @return Подпись в формате Base64
     */
    public static String generateHmacSha256Signature(String data, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_SHA256_ALGORITHM);
            SecretKeySpec secretKeySpec = new SecretKeySpec(secret.getBytes(), HMAC_SHA256_ALGORITHM);
            mac.init(secretKeySpec);
            byte[] rawHmac = mac.doFinal(data.getBytes());
            return Base64.getEncoder().encodeToString(rawHmac);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException("Failed to generate HMAC SHA256 signature", e);
        }
    }
    
    /**
     * Очищает конфиденциальные данные из памяти
     * 
     * @param data Данные для очистки
     */
    public static void clearSensitiveData(char[] data) {
        if (data != null) {
            for (int i = 0; i < data.length; i++) {
                data[i] = 0;
            }
        }
    }
    
    /**
     * Очищает конфиденциальные данные из памяти
     * 
     * @param data Данные для очистки
     */
    public static void clearSensitiveData(StringBuilder data) {
        if (data != null) {
            for (int i = 0; i < data.length(); i++) {
                data.setCharAt(i, '0');
            }
            data.delete(0, data.length());
        }
    }
}
