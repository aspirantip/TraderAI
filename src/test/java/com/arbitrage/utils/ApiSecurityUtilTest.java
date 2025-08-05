package com.arbitrage.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApiSecurityUtilTest {
    
    @Test
    void testGenerateHmacSha256Signature() {
        // Тестовые данные
        String data = "timestamp=1609459200000";
        String secret = "test_secret_key";
        
        // Генерируем подпись
        String signature = ApiSecurityUtil.generateHmacSha256Signature(data, secret);
        
        // Проверяем, что подпись не пустая
        assertNotNull(signature);
        assertFalse(signature.isEmpty());
        
        // Проверяем, что одна и та же подпись генерируется повторно
        String signature2 = ApiSecurityUtil.generateHmacSha256Signature(data, secret);
        assertEquals(signature, signature2);
    }
    
    @Test
    void testClearSensitiveDataCharArray() {
        // Создаем тестовый массив
        char[] sensitiveData = "secret_key".toCharArray();
        
        // Очищаем данные
        ApiSecurityUtil.clearSensitiveData(sensitiveData);
        
        // Проверяем, что данные очищены
        for (char c : sensitiveData) {
            assertEquals(0, c);
        }
    }
    
    @Test
    void testClearSensitiveDataStringBuilder() {
        // Создаем тестовый StringBuilder
        StringBuilder sensitiveData = new StringBuilder("secret_key");
        
        // Очищаем данные
        ApiSecurityUtil.clearSensitiveData(sensitiveData);
        
        // Проверяем, что данные очищены
        assertEquals(0, sensitiveData.length());
    }
    
    @Test
    void testGenerateHmacSha256SignatureWithDifferentData() {
        // Тестовые данные
        String data1 = "timestamp=1609459200000";
        String data2 = "timestamp=1609459201000";
        String secret = "test_secret_key";
        
        // Генерируем подписи
        String signature1 = ApiSecurityUtil.generateHmacSha256Signature(data1, secret);
        String signature2 = ApiSecurityUtil.generateHmacSha256Signature(data2, secret);
        
        // Проверяем, что подписи разные
        assertNotEquals(signature1, signature2);
    }
}
