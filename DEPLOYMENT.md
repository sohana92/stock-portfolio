# Stock Portfolio - Deployment Guide

## Quick Start (Local)

1. **MySQL**: Create database `stock_portfolio_db`
2. **application.properties**: Set `spring.datasource.password` to your MySQL password
3. **Run**: `mvn spring-boot:run` or run `StockPortfolioApplication` from IDE
4. **Dashboard**: Open http://localhost:8080

---

## 1. Deploy Backend (Spring Boot)

### Option A: Railway
1. Sign up at [railway.app](https://railway.app)
2. New Project → Deploy from GitHub (connect your repo)
3. Add MySQL plugin (or use external DB)
4. Set env vars: `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`, `STOCK_API_KEY`
5. Deploy; Railway builds `mvn package` and runs the JAR

### Option B: Render
1. Sign up at [render.com](https://render.com)
2. New → Web Service → Connect repo
3. Build: `mvn clean package -DskipTests`
4. Start: `java -jar target/stock-portfolio-0.0.1-SNAPSHOT.jar`
5. Add MySQL from Render dashboard or use PlanetScale

### Option C: AWS / Heroku
- **AWS**: Use Elastic Beanstalk or ECS; store secrets in Parameter Store
- **Heroku**: `heroku create` → add ClearDB/PlanetScale add-on → `git push heroku main`

---

## 2. Database (MySQL)

### PlanetScale (Free tier)
1. Sign up at [planetscale.com](https://planetscale.com)
2. Create database `stock_portfolio_db`
3. Copy connection string (use `?sslMode=VERIFY_IDENTITY`)
4. Set in `application.properties`:
   ```
   spring.datasource.url=jdbc:mysql://host/db?sslMode=VERIFY_IDENTITY
   spring.datasource.username=xxx
   spring.datasource.password=xxx
   ```

### AWS RDS
1. Create MySQL instance in RDS
2. Set security group to allow your app’s IP
3. Use the RDS endpoint in `spring.datasource.url`

---

## 3. Stock API Key

1. Get free key: [Alpha Vantage](https://www.alphavantage.co/support/#api-key)
2. Set in `application.properties`:
   ```
   stock.api.key=YOUR_KEY
   ```
3. Free tier: 25 requests/day, 5/min — use sparingly or add caching

---

## 4. Deploy Frontend

The dashboard is served by Spring Boot from `src/main/resources/static/`.  
If the backend is at `https://your-api.railway.app`, update the API base URL in `index.html`:

```javascript
const API = 'https://your-api.railway.app/api';
```

### Standalone Frontend (Vercel/Netlify)
1. Copy `index.html` and assets to a new folder
2. Update `API` to your backend URL
3. Deploy to Vercel or Netlify (static site)
4. Enable CORS on the backend (already has `@CrossOrigin` on controllers)

---

## 5. Environment Variables (Production)

| Variable | Description |
|---------|-------------|
| `SPRING_DATASOURCE_URL` | JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | DB user |
| `SPRING_DATASOURCE_PASSWORD` | DB password |
| `STOCK_API_KEY` | Alpha Vantage API key |

Use `application.properties` overrides or `-D` flags:
```
java -jar app.jar -Dspring.datasource.password=xxx -Dstock.api.key=xxx
```

---

## 6. Interview Prep - Architecture Overview

- **Layers**: Controller → Service → Repository → Entity
- **Request flow**: REST → Controller → Service (business logic) → Repository (JPA) → MySQL
- **Adding Auth**: Spring Security + JWT filter; validate token in `@PreAuthorize` or filter
- **Adding Caching**: `@Cacheable` on `LiveStockService.fetchLivePrice` with short TTL (e.g. 5 min)
