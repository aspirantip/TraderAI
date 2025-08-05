# Trading AI Project Brief

## Project Overview
Development of a multi-agent arbitrage trading system that identifies and executes triangular arbitrage opportunities between three cryptocurrency exchanges accessible from Russia: Binance, Bybit, and MEXC.

## Core Requirements
1. **Triangular Arbitrage Detection**: System must identify profitable triangular arbitrage opportunities between BTC/USDT, ETH/BTC, and ETH/USDT trading pairs
2. **Multi-Agent Architecture**: Implementation of three distinct agents:
   - Arbitrage Detection Agent
   - Trading Execution Agent  
   - Risk Management Agent
3. **Exchange Integration**: Full API integration with Binance, Bybit, and MEXC
4. **Spring AI Framework**: Implementation using Spring AI for agent intelligence
5. **Security**: Secure storage and handling of API keys
6. **Logging**: Comprehensive transaction and system logging
7. **Monitoring**: Prometheus/Grafana integration for system metrics

## Technical Stack
- Java 17
- Spring Boot 3.1.0
- Spring AI
- Maven
- Docker
- Prometheus/Grafana for monitoring

## Deployment
- Self-hosted on dedicated server
- Docker containerization
- Environment-based configuration

## Project Goals
1. Educational implementation of multi-agent trading systems
2. Practical application of Spring AI in financial contexts
3. Demonstration of arbitrage trading concepts
4. Foundation for potential future enhancements

## Success Criteria
- System can detect arbitrage opportunities in real-time
- Secure execution of trades across multiple exchanges
- Proper risk management implementation
- Comprehensive logging and monitoring
- Stable, containerized deployment
