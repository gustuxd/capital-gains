# Capital Gains Tax Calculator

A CLI application that calculates capital gains tax for stock operations using Hexagonal Architecture in Java.

## Architecture

This project follows **Hexagonal Architecture** (Ports and Adapters) principles:

### Domain Layer (Core Business Logic)
- **Models**: `Operation`, `Portfolio`, `TaxResult`, `OperationType`
- **Services**: `CapitalGainsTaxCalculator` - implements tax calculation rules
- **Ports**: 
  - Input: `CalculateTaxUseCase` - main use case interface
  - Output: `OperationReader`, `TaxResultWriter` - secondary ports

### Application Layer
- **Services**: `CapitalGainsTaxService` - orchestrates domain logic

### Infrastructure Layer
- **Input Adapters**: `ConsoleInputAdapter` - reads JSON from stdin
- **Output Adapters**: `ConsoleOutputAdapter` - writes JSON to stdout
- **Configuration**: `ApplicationConfig` - dependency injection
- **Main**: `CapitalGainsApplication` - application entrypoint

### Project Structure

```
src/main/java/com/nubank/capitalgains/
├── domain/
│   ├── model/           # Domain entities and value objects
│   ├── service/         # Domain services
│   └── port/           # Interfaces (ports)
├── application/         # Application services
├── infrastructure/
│   ├── adapter/        # Input/Output adapters
│   └── config/         # Configuration and wiring
└── CapitalGainsApplication.java  # Main entry point
```

## Business Rules

- **Tax Rate**: 20% on profits from sell operations
- **Weighted Average**: Calculates weighted average price for profit/loss determination
- **Loss Carryforward**: Deducts accumulated losses from future profits
- **Tax Exemption**: No tax on operations <= $20.000 total value
- **Buy Operations**: Never taxed

# Usage

## Gradle

### Step 1: Build the Project

```bash
./gradlew build
```

### Step 2: Run the Application

```bash
./gradlew run
```

## Docker

### Step 1: Build the Docker Image
```bash
docker build -t capital-gains .
```

### Step 2: Run the Docker Container

```bash
docker run -i --rm capital-gains
```

### Input Format
Once the application starts, it will wait for JSON input via stdin. You can pipe input or type directly:
```
[{"operation":"buy", "unit-cost":10.00, "quantity": 100}]
[{"operation":"buy", "unit-cost":10.00, "quantity": 10000},{"operation":"sell", "unit-cost":20.00, "quantity": 5000}]
```

### Output Format
The application outputs JSON arrays to stdout:
```
[{"tax":0.0}]
[{"tax":0.0},{"tax":10000.0}]
```

## Dependencies

- **Jackson**: JSON processing (`com.fasterxml.jackson.core:jackson-databind:2.15.2`)
- **JUnit 5**: Testing framework

## Testing

Run tests with:
```bash
./gradlew test
```

## Design Decisions

* **Hexagonal Architecture**: Clean separation of concerns, testable domain logic
* **Immutable Value Objects**: Usage of Java Records for `Operation` and `TaxResult`
* **Domain-Driven Design**: `Portfolio` as aggregate root managing state
* **Dependency Inversion**: Domain depends on abstractions, not implementations
* **Code formatting**: Usage of [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
