# Trading AI System Patterns

## Architecture Overview
The system follows a multi-agent architecture with three core agents communicating through a message-based system:

```
[Arbitrage Agent] → [Risk Agent] → [Trading Agent]
         ↑                              ↓
[Exchange APIs] ← [Market Data] → [Order Book]
```

## Agent Patterns

### Arbitrage Detection Agent
- **Pattern**: Observer/Event-driven
- **Responsibilities**: 
  - Monitor exchange price feeds
  - Calculate triangular arbitrage opportunities
  - Trigger risk assessment
- **Communication**: Publishes opportunities to Risk Agent

### Risk Management Agent
- **Pattern**: Filter/Gateway
- **Responsibilities**:
  - Validate arbitrage opportunities
  - Apply risk rules (position sizing, stop-losses)
  - Approve/reject trade execution
- **Communication**: Receives opportunities, responds with approval

### Trading Execution Agent
- **Pattern**: Command/Executor
- **Responsibilities**:
  - Execute approved trades
  - Manage order lifecycle
  - Update position tracking
- **Communication**: Receives approved trades, reports execution results

## Exchange Integration Pattern
- **Pattern**: Adapter/Facade
- **Implementation**: Each exchange has a service class implementing common interface
- **Key Methods**: 
  - `getTicker(String pair)` - Get current price
  - `placeOrder(Order order)` - Execute trade
  - `getBalance(String asset)` - Check account balance

## Security Pattern
- **Pattern**: Facade with Encryption
- **Implementation**: Centralized security utility for API key management
- **Key Features**:
  - Environment variable based configuration
  - Secure HTTP client configuration
  - Request signing for exchanges requiring it

## Logging Pattern
- **Pattern**: Structured Logging
- **Implementation**: Centralized logger with standardized formats
- **Key Elements**:
  - Timestamped entries
  - Structured data for parsing
  - Different log levels (INFO, WARN, ERROR)
  - File rotation and retention

## Monitoring Pattern
- **Pattern**: Metrics Collection
- **Implementation**: Micrometer with Prometheus registry
- **Key Metrics**:
  - Arbitrage detection rate
  - Trade success/failure counts
  - System performance metrics
  - Error rates and types

## Configuration Pattern
- **Pattern**: Externalized Configuration
- **Implementation**: Spring Boot application.properties with environment override
- **Key Configurations**:
  - Exchange API endpoints
  - Risk parameters
  - Logging levels
  - Monitoring settings
