# Техническое задание: Мультиагентная система арбитражной торговли между биржами

## 1. Введение
Разработать систему для треугольного арбитража криптовалют между тремя биржами, доступными из России (Binance, Bybit, MEXC), с использованием Spring AI. Система должна включать три агента: обнаружение арбитражных возможностей, торговый агент и агент управления рисками. 

## 2. Требования
- **Треугольный арбитраж**: Поиск разницы в курсах между парами BTC/USDT → ETH/BTC → ETH/USDT
- **Биржи**: 
  - Binance (https://www.binance.com)w
  - Bybit (https://www.bybit.com)
  - MEXC (https://www.mexc.com)
- **Технологии**: Spring AI, Java 17, Maven
- **API ключи**:
  - Binance: API_KEY_BINANCE
  - Bybit: API_KEY_BYBIT
  - MEXC: API_KEY_MEXC
- **Логирование**: Сохранение всех сделок в файл с timestamp, объемом, прибылью/убытком

## 3. Архитектура
```
[Arbitrage Agent] → [Risk Agent] → [Trading Agent]
         ↑                              ↓
[Exchange APIs] ← [Market Data] → [Order Book]
```

## 4. Агенты
### 4.1 Агент обнаружения арбитража
- Периодически проверяет курсы:
  - Binance: BTC/USDT
  - Bybit: ETH/BTC
  - MEXC: ETH/USDT
- Рассчитывает теоретическую прибыль:
  ```
  (BTC/USDT * ETH/BTC * USDT/ETH) - 1 > 0.01
  ```
- Использует Spring AI для анализа данных

### 4.2 Торговый агент
- Автоматически выполняет сделки при обнаружении арбитража
- Поддерживает:
  - Ордера на спот-торговлю
  - Управление лимитами
  - Отслеживание статуса ордеров

### 4.3 Агент управления рисками
- Основные стратегии:
  - Ограничение объема сделок (max 5% от баланса)
  - Стоп-лосс при убытке > 2%
  - Диверсификация по активам
- Мониторинг:
  - Волатильности пар
  - Ликвидности на биржах
  - Состояния API-ключей

## 5. Логирование
- Формат логов:
  ```
  [2025-08-05 00:00:01] 
  Arbitrage opportunity detected: 
  - Buy BTC on Binance at 30,000 USDT
  - Sell ETH on Bybit at 1,500 BTC
  - Sell USDT on MEXC at 0.05 ETH
  - Potential profit: 12.7%
  ```
- Хранение в `logs/arbitrage-20250805.md`

## 6. Развертка
- Сервер: Ubuntu 22.04
- Зависимости:
  - Java 17
  - Maven
  - Spring AI 1.0.0
- Запуск:
  ```
  ./mvnw spring-boot:run
  ```

## 7. Дополнительно
- Использовать Spring AI для:
  - Обработки потоков данных
  - Нейронных моделей для прогнозирования
- Добавить тестирование:
  - Юнит-тесты для агентов
  - Интеграционные тесты с mock-брокерами

## 8. Конфигурация безопасности
- Хранение API-ключей в переменных окружения:
  ```bash
  export BINANCE_API_KEY=your_key
  export BINANCE_SECRET=your_secret
  export BYBIT_API_KEY=your_key
  export BYBIT_SECRET=your_secret
  export MEXC_API_KEY=your_key
  export MEXC_SECRET=your_secret
  ```

## 9. Детализация тестов
### 10.1 Юнит-тесты
- ArbitrageAgentTest: проверка расчета прибыльности
- RiskAgentTest: тестирование триггеров стоп-лосса
- TradingAgentTest: проверка корректности ордеров
- Mock-объекты бирж для изолированного тестирования

### 10.2 Интеграционные тесты
- Тестирование полного цикла арбитража
- Проверка обработки ошибок API
- Тестирование восстановления после сбоя

### 10.3 Нагрузочное тестирование
- JMeter-сценарии для проверки производительности
- Тестирование на 100+ параллельных арбитражных операций
- Проверка утечек памяти при длительной работе

## 11. Диаграмма последовательности
```plantuml
@startuml
actor User
participant ArbitrageAgent
participant TradingAgent
participant RiskAgent
participant ExchangeAPI

User -> ArbitrageAgent: Запуск мониторинга
loop каждые 5 секунд
  ArbitrageAgent -> ExchangeAPI: Получить котировки
  ExchangeAPI --> ArbitrageAgent: Курсы
  ArbitrageAgent -> RiskAgent: Проверка рисков
  RiskAgent --> ArbitrageAgent: Разрешение/запрет
  alt прибыльность > 1%
    ArbitrageAgent -> TradingAgent: Уведомление об арбитраже
    TradingAgent -> ExchangeAPI: Выполнить сделки
    ExchangeAPI --> TradingAgent: Результаты
    TradingAgent -> RiskAgent: Обновление статистики
  end
end
@enduml
```

## 12. Структура проекта
```
src/main/java/com/arbitrage/
├── agents/
│   ├── ArbitrageAgent.java
│   ├── TradingAgent.java
│   └── RiskAgent.java
├── config/
│   ├── SecurityConfig.java
│   └── ExchangeConfig.java
├── models/
│   ├── ArbitrageOpportunity.java
│   └── TradeResult.java
├── services/
│   ├── BinanceService.java
│   ├── BybitService.java
│   └── MEXCService.java
└── utils/
    ├── Logger.java
    └── RiskCalculator.java
```

## 13. Примеры использования
### 13.1 Запуск системы
```bash
# Установка зависимостей
./mvnw install

# Запуск с дефолтными настройками
./mvnw spring-boot:run

# Запуск с кастомными параметрами
./mvnw spring-boot:run -Dspring.profiles.active=production
```

### 13.2 Проверка статуса
```bash
curl http://localhost:8080/api/status
```

### 13.3 Получение статистики
```bash
curl http://localhost:8080/api/stats
```

## 14. План реализации (20 шагов)

### Фаза 1: Подготовка и настройка окружения (Шаги 1-5)
1. **Инициализация Maven проекта** - Создать структуру Spring Boot приложения
2. **Настройка зависимостей** - Добавить Spring AI, Web, Security в pom.xml
3. **Конфигурация Git** - Инициализировать репозиторий и настроить .gitignore
4. **Создание базовой структуры пакетов** - agents, config, models, services, utils
5. **Настройка логирования** - Подключить Logback и создать конфигурацию

### Фаза 2: Реализация агентов (Шаги 6-12)
6. **Разработка модели данных** - Создать классы ArbitrageOpportunity, TradeResult
7. **Реализация ArbitrageAgent** - Логика обнаружения арбитражных возможностей
8. **Реализация RiskAgent** - Стратегии управления рисками и стоп-лоссы
9. **Реализация TradingAgent** - Выполнение торговых операций
10. **Интеграция с Binance API** - Подключение и тестирование методов
11. **Интеграция с Bybit API** - Подключение и тестирование методов
12. **Интеграция с MEXC API** - Подключение и тестирование методов

### Фаза 3: Тестирование и безопасность (Шаги 13-17)
13. **Разработка юнит-тестов** - Тесты для всех агентов и сервисов
14. **Создание mock-объектов бирж** - Для изолированного тестирования
15. **Реализация конфигурации безопасности** - Хранение API-ключей, 2FA
16. **Тестирование интеграции** - Проверка полного цикла арбитража
17. **Нагрузочное тестирование** - Проверка производительности системы

### Фаза 4: Доработка и развертывание (Шаги 18-20)
18. **Оптимизация алгоритмов** - Улучшение скорости обнаружения арбитража
19. **Добавление мониторинга** - Интеграция с Prometheus/Grafana
20. **Финальное тестирование и развертывание** - Запуск на production сервере
