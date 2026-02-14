# E-Commerce Microservices Platform

A full-stack e-commerce platform built with Spring Boot microservices backend and React frontend, featuring product search, shopping cart, and secure payment processing.

## 🏗️ Architecture

### Microservices
- **Product Service** - Product catalog management with Elasticsearch integration
- **Cart Service** - Shopping cart operations with session management
- **Order Service** - Order processing and Stripe payment integration
- **User Service** - Authentication and user management with Spring Security

### Frontend
- **React + TypeScript** - Modern UI with responsive design
- **React Query** - Server state management
- **React Router** - Client-side routing
- **Axios** - HTTP client for API communication

## 🛠️ Tech Stack

### Backend
- Java 17
- Spring Boot 3.2
- Spring Cloud Gateway (API Gateway)
- Spring Security (JWT Authentication)
- MySQL 8.0
- Elasticsearch 8.x
- Redis (Session & Caching)
- Stripe API
- Docker & Docker Compose

### Frontend
- React 18
- TypeScript
- TailwindCSS
- React Query
- Axios
- Stripe React Elements

## 📁 Project Structure

```
ecommerce-platform/
├── backend/
│   ├── api-gateway/           # Spring Cloud Gateway
│   ├── product-service/       # Product catalog & search
│   ├── cart-service/          # Shopping cart management
│   ├── order-service/         # Order & payment processing
│   ├── user-service/          # Authentication & users
│   └── common/                # Shared utilities & DTOs
├── frontend/
│   └── ecommerce-ui/          # React application
├── docker-compose.yml         # All services orchestration
└── README.md
```

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Node.js 18+
- Docker & Docker Compose
- Maven 3.8+
- Stripe API keys

### Environment Setup

1. **Clone the repository**
```bash
git clone <your-repo-url>
cd ecommerce-platform
```

2. **Set up environment variables**

Create `.env` file in the root directory:
```env
# Database
MYSQL_ROOT_PASSWORD=root123
MYSQL_DATABASE=ecommerce

# Elasticsearch
ELASTIC_PASSWORD=elastic123

# Redis
REDIS_PASSWORD=redis123

# Stripe
STRIPE_SECRET_KEY=your_stripe_secret_key
STRIPE_PUBLISHABLE_KEY=your_stripe_publishable_key

# JWT
JWT_SECRET=your-256-bit-secret-key
JWT_EXPIRATION=86400000
```

3. **Start infrastructure services**
```bash
docker-compose up -d mysql elasticsearch redis
```

4. **Build and run backend services**
```bash
cd backend
mvn clean install
# Start each service or use docker-compose
docker-compose up -d api-gateway product-service cart-service order-service user-service
```

5. **Start frontend**
```bash
cd frontend/ecommerce-ui
npm install
npm start
```

6. **Access the application**
- Frontend: http://localhost:3000
- API Gateway: http://localhost:8080
- Elasticsearch: http://localhost:9200

## 🔑 Key Features

### Product Management
- ✅ Product CRUD operations
- ✅ Elasticsearch-powered faceted search
- ✅ Category & tag filtering
- ✅ Price range filtering
- ✅ Sort by price, rating, popularity
- ✅ Product images with CDN support

### Shopping Cart
- ✅ Add/remove/update cart items
- ✅ Session-based cart persistence
- ✅ Real-time price calculations
- ✅ Stock validation
- ✅ Cart abandonment tracking

### Order Processing
- ✅ Secure checkout flow
- ✅ Stripe payment integration
- ✅ Order confirmation emails
- ✅ Order history
- ✅ Payment webhook handling
- ✅ Idempotent payment processing

### User Management
- ✅ JWT-based authentication
- ✅ User registration & login
- ✅ Password encryption (BCrypt)
- ✅ Role-based access control (RBAC)
- ✅ Profile management
- ✅ Address management

## 📊 API Documentation

API documentation is available via Swagger UI at:
- Product Service: http://localhost:8081/swagger-ui.html
- Cart Service: http://localhost:8082/swagger-ui.html
- Order Service: http://localhost:8083/swagger-ui.html
- User Service: http://localhost:8084/swagger-ui.html

## 🧪 Testing

### Backend Tests
```bash
cd backend
mvn test                    # Run all tests
mvn test -Dtest=ProductServiceTest  # Run specific test
```

### Frontend Tests
```bash
cd frontend/ecommerce-ui
npm test                    # Run tests
npm run test:coverage       # With coverage
```

### Integration Tests
```bash
cd backend
mvn verify -P integration-tests
```

## 🔒 Security Features

- JWT token-based authentication
- Password hashing with BCrypt
- CORS configuration
- Rate limiting on API Gateway
- SQL injection prevention (JPA/Hibernate)
- XSS protection headers
- HTTPS enforcement (production)

## 📈 Performance Optimizations

- Elasticsearch for fast product search (20% improvement over SQL)
- Redis caching for frequently accessed data
- Database indexing on key columns
- Lazy loading for product images
- Connection pooling (HikariCP)
- Async processing for emails/notifications

## 🐳 Docker Deployment

```bash
# Build all services
docker-compose build

# Start entire platform
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down
```

## 📝 Development Workflow

1. Create feature branch from `main`
2. Develop feature with unit tests
3. Run integration tests locally
4. Create pull request
5. Code review
6. Merge to main after CI passes

## 🎯 Future Enhancements

- [ ] Kubernetes deployment
- [ ] Service mesh (Istio)
- [ ] Event-driven architecture (Kafka)
- [ ] Recommendation engine
- [ ] Admin dashboard
- [ ] Mobile app (React Native)
- [ ] GraphQL API
- [ ] Multi-language support
- [ ] Analytics dashboard

## 📧 Contact

Your Name - your.email@example.com

Project Link: [https://github.com/yourusername/ecommerce-platform](https://github.com/yourusername/ecommerce-platform)

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

---

**Star ⭐ this repo if you find it helpful!**# E-commerce-Backend-with-Microservices.
