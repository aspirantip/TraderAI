# Мультиагентная система арбитражной торговли

## Описание
Система для треугольного арбитража криптовалют между тремя биржами (BitGet, Bybit, MEXC) с использованием Spring AI. Система включает три агента: обнаружение арбитражных возможностей, торговый агент и агент управления рисками.

## Архитектура
```
[Arbitrage Agent] → [Risk Agent] → [Trading Agent]
         ↑                              ↓
[Exchange APIs] ← [Market Data] → [Order Book]
```

## Требования
- Docker и Docker Compose
- API ключи от бирж BitGet, Bybit, MEXC

## Развертывание

### 1. Клонирование репозитория
```bash
git clone <repository-url>
cd TradingAI
```

### 2. Настройка переменных окружения
Создайте файл `.env` в корневой директории проекта:
```bash
BITGET_API_KEY=your_bitget_api_key
BITGET_SECRET=your_bitget_secret
BYBIT_API_KEY=your_bybit_api_key
BYBIT_SECRET=your_bybit_secret
MEXC_API_KEY=your_mexc_api_key
MEXC_SECRET=your_mexc_secret
ADMIN_PASSWORD=your_admin_password
GRAFANA_PASSWORD=your_grafana_password
```

### 3. Запуск системы
```bash
docker-compose up -d
```

### 4. Доступ к сервисам
- Основное приложение: http://localhost:8080
- Prometheus: http://localhost:9090
- Grafana: http://localhost:3000

## Использование

### Эндпоинты API
- `GET /api/status` - Проверка статуса системы
- `GET /api/stats` - Получение статистики торговли
- `POST /api/start` - Запуск мониторинга арбитражных возможностей
- `POST /api/stop` - Остановка мониторинга

### Мониторинг
- Prometheus собирает метрики по адресу: http://localhost:9090
- Grafana доступна по адресу: http://localhost:3000
  - Логин: admin
  - Пароль: ${GRAFANA_PASSWORD}

## Тестирование
Для запуска тестов выполните:
```bash
mvn test
```

## Логирование
Логи сохраняются в директории `logs/` в формате:
```
[YYYY-MM-DD HH:MM:SS] 
Arbitrage opportunity detected: 
- Buy BTC on BitGet at XXX USDT
- Sell ETH on Bybit at XXX BTC
- Sell USDT on MEXC at XXX ETH
- Potential profit: XX.X%
```

## Безопасность
- Все API ключи хранятся в переменных окружения
- Доступ к API ограничен по IP адресам
- Конфиденциальные данные шифруются в памяти
