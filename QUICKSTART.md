# Quick Start Guide - E-Commerce Platform

## Prerequisites Installation

### 1. Install Java 17
```bash
# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-17-jdk

# macOS (using Homebrew)
brew install openjdk@17

# Verify installation
java -version
```

### 2. Install Maven
```bash
# Ubuntu/Debian
sudo apt install maven

# macOS
brew install maven

# Verify installation
mvn -version
```

### 3. Install Node.js 18+
```bash
# Ubuntu/Debian
curl -fsSL https://deb.nodesource.com/setup_18.x | sudo -E bash -
sudo apt install -y nodejs

# macOS
brew install node@18

# Verify installation
node --version
npm --version
```

### 4. Install Docker & Docker Compose
```bash
# Ubuntu/Debian
sudo apt install docker.io docker-compose

# macOS
# Download Docker Desktop from https://www.docker.com/products/docker-desktop

# Verify installation
docker --version
docker-compose --version
```

## Project Setup

### Step 1: Clone and Configure

```bash
# Navigate to project directory
cd ecommerce-platform

# Copy environment file
cp .env.example .env

# Edit .env with your values
nano .env
```

### Step 2: Get Stripe API Keys

1. Sign up at https://stripe.com
2. Go to Developers → API Keys
3. Copy your test keys to `.env`:
   - `STRIPE_SECRET_KEY=sk_test_...`
   - `STRIPE_PUBLISHABLE_KEY=pk_test_...`

### Step 3: Start Infrastructure

```bash
# Start MySQL, Elasticsearch, and Redis
docker-compose up -d mysql elasticsearch redis

# Wait for services to be healthy (30-60 seconds)
docker-compose ps

# Check logs if needed
docker-compose logs -f mysql
docker-compose logs -f elasticsearch
```

### Step 4: Build Backend Services

```bash
# Navigate to backend directory
cd backend

# Build all services (this will take 5-10 minutes first time)
mvn clean install -DskipTests

# Or build individual services
cd product-service && mvn clean package
cd ../cart-service && mvn clean package
# ... etc
```

### Step 5: Start Backend Services

Option A - Using Docker (Recommended):
```bash
# From project root
docker-compose up -d

# Check logs
docker-compose logs -f product-service
docker-compose logs -f api-gateway
```

Option B - Running Locally (Development):
```bash
# Terminal 1 - Discovery Service
cd backend/discovery-service
mvn spring-boot:run

# Terminal 2 - API Gateway
cd backend/api-gateway
mvn spring-boot:run

# Terminal 3 - Product Service
cd backend/product-service
mvn spring-boot:run

# Terminal 4 - Cart Service
cd backend/cart-service
mvn spring-boot:run

# Terminal 5 - Order Service
cd backend/order-service
mvn spring-boot:run

# Terminal 6 - User Service
cd backend/user-service
mvn spring-boot:run
```

### Step 6: Start Frontend

```bash
# Navigate to frontend directory
cd frontend/ecommerce-ui

# Install dependencies (first time only)
npm install

# Start development server
npm run dev

# Frontend will be available at http://localhost:3000
```

## Verification

### Check Service Health

```bash
# API Gateway
curl http://localhost:8080/actuator/health

# Product Service
curl http://localhost:8081/actuator/health

# Elasticsearch
curl http://localhost:9200/_cluster/health

# MySQL
docker exec -it ecommerce-mysql mysql -uroot -proot123 -e "SHOW DATABASES;"
```

### Test API Endpoints

```bash
# Search products
curl -X POST http://localhost:8080/api/products/search \
  -H "Content-Type: application/json" \
  -d '{"page": 0, "size": 10}'

# Get product by ID
curl http://localhost:8080/api/products/1
```

### Access Services

- **Frontend**: http://localhost:3000
- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761
- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **Elasticsearch**: http://localhost:9200
- **Kibana** (if added): http://localhost:5601

## Common Issues & Solutions

### Issue: Port already in use
```bash
# Find process using port
sudo lsof -i :8080
# Kill the process
kill -9 <PID>
```

### Issue: Docker services won't start
```bash
# Remove all containers and volumes
docker-compose down -v
# Start fresh
docker-compose up -d
```

### Issue: MySQL connection failed
```bash
# Check MySQL is running
docker ps | grep mysql
# Check logs
docker logs ecommerce-mysql
# Wait longer - MySQL can take 30-60 seconds to be ready
```

### Issue: Elasticsearch won't start
```bash
# Increase Docker memory to at least 4GB
# Check vm.max_map_count (Linux)
sudo sysctl -w vm.max_map_count=262144
```

### Issue: Maven build fails
```bash
# Clean Maven cache
rm -rf ~/.m2/repository
# Rebuild
mvn clean install
```

### Issue: Frontend build fails
```bash
# Clear node_modules
rm -rf node_modules package-lock.json
# Reinstall
npm install
```

## Development Workflow

### Making Changes

1. **Backend**: 
   - Edit Java files
   - Rebuild: `mvn clean package`
   - Restart service

2. **Frontend**: 
   - Edit React files
   - Hot reload automatic with `npm run dev`

### Running Tests

```bash
# Backend tests
cd backend/product-service
mvn test

# Frontend tests
cd frontend/ecommerce-ui
npm test
```

### Adding Sample Data

```bash
# Use Postman or curl to create products
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Sample Product",
    "sku": "SKU001",
    "description": "This is a sample product",
    "price": 29.99,
    "stockQuantity": 100,
    "category": "Electronics",
    "tags": ["new", "popular"]
  }'
```

## Production Deployment

### Using Docker Compose
```bash
# Build all images
docker-compose build

# Start all services
docker-compose up -d

# Scale services
docker-compose up -d --scale product-service=3
```

### Environment Variables for Production
Update `.env` with production values:
- Use strong passwords
- Use production Stripe keys
- Set proper JWT secret (256+ bits)
- Configure proper database backups

## Next Steps

1. **Add More Products**: Use the API or create a seeder script
2. **Configure Email**: Set up SMTP for order confirmations
3. **Add More Services**: Implement notification service, review service
4. **Set up CI/CD**: Configure GitHub Actions or Jenkins
5. **Monitor**: Add Prometheus + Grafana for monitoring
6. **Security**: Configure SSL/TLS, API rate limiting
7. **Testing**: Add E2E tests with Cypress or Playwright

## Getting Help

- Check logs: `docker-compose logs -f <service-name>`
- Review service health: `curl http://localhost:8080/actuator/health`
- Check GitHub issues
- Review Spring Boot documentation
- Check React documentation

## Useful Commands

```bash
# View all running containers
docker ps

# Stop all services
docker-compose down

# View service logs
docker-compose logs -f product-service

# Restart a service
docker-compose restart product-service

# Execute commands in container
docker exec -it ecommerce-mysql bash

# Clean everything
docker-compose down -v
docker system prune -a
```
