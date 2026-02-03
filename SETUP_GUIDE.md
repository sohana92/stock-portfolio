# Portfolio Dashboard - Setup & Run Guide

## Overview

This portfolio dashboard connects to the **Yahoo Finance API** via the [yahoofinance-api](https://github.com/sstrickx/yahoofinance-api) Java library for live stock, forex, crypto, and mutual fund data.

## Prerequisites

- **Java 17** or higher
- **MySQL** (for portfolio, transactions, holdings - Dashboard summary data)
- **Maven** or **Gradle** (use the wrapper: `mvnw` or `gradlew`)

## Quick Start

### 1. Configure MySQL (if using database features)

Edit `src/main/resources/application.properties`:
```
spring.datasource.url=jdbc:mysql://localhost:3306/stock_portfolio_db?...
spring.datasource.username=your_username
spring.datasource.password=your_password
```

Create the database:
```sql
CREATE DATABASE stock_portfolio_db;
```

### 2. Run the Backend

**Using Maven:**
```bash
mvn spring-boot:run
```

**Without MySQL (uses in-memory H2):**
```bash
mvn spring-boot:run -Dspring.profiles.active=h2
```

**Using Gradle:**
```bash
./gradlew bootRun
```

**Using Maven Wrapper (if mvn not in PATH):**
```bash
./mvnw spring-boot:run
```

The server starts on **http://localhost:8080**

### 3. Open the Dashboard

**IMPORTANT:** Always open the dashboard at:
```
http://localhost:8080
```
Do NOT open the HTML file directly (file://) – the app must be served by the backend. If the backend is down, demo data will show in the UI when possible.

## Features Implemented

| Section | Description | API Endpoint |
|---------|-------------|--------------|
| **Dashboard** | Portfolio summary, charts, trending stocks, transactions | `/api/portfolio/*`, `/api/market/trending` |
| **Stock** | Search stocks, view quotes, price history | `/api/market/stocks/quote/{symbol}` |
| **Mutual Fund** | Popular mutual fund prices | `/api/market/mutual-funds` |
| **News** | Financial news (placeholder) | `/api/market/news` |
| **Forex** | Live forex rates (USD pairs) | `/api/market/forex` |
| **Crypto** | Live crypto prices (BTC, ETH, etc.) | `/api/market/crypto` |
| **Settings** | Refresh interval, currency, theme | Local preferences |

## Yahoo Finance API

- **No API key required** – Yahoo Finance is free
- **Rate limits** – Avoid excessive requests; the app uses sensible refresh intervals
- **Data source** – All live prices come from Yahoo Finance

## File Structure

```
src/main/resources/static/
├── index.html    # Main dashboard UI
├── styles.css    # Dark theme styling
└── app.js        # API calls, charts, navigation

src/main/java/com/stockportfolio/
├── controller/
│   └── MarketDataController.java   # Yahoo Finance endpoints
└── service/
    ├── YahooFinanceDataService.java # Yahoo Finance integration
    └── dto/                          # Data transfer objects
```

## Troubleshooting

1. **"Failed to load" errors** – Ensure the backend is running on port 8080
2. **MySQL connection errors** – Check DB credentials; or use H2 for testing by adding `spring-boot-starter-data-jpa` with H2
3. **No portfolio data** – Add users and holdings via the API; Dashboard summary needs DB data
4. **Trending/Crypto/Forex work without DB** – These use Yahoo Finance directly
