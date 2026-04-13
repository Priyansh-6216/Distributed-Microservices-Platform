# 🏗️ Distributed Microservices Platform

A production-grade distributed microservices platform demonstrating real-world architecture patterns including polyglot services (Java + Python), REST API communication, design patterns, CI/CD automation, multi-environment deployment, and zero-downtime strategies.

---

## 📐 Architecture Overview

```
                         ┌──────────────────────┐
                         │   🌐 Client/Browser   │
                         └──────────┬───────────┘
                                    │
                         ┌──────────▼───────────┐
                         │  🚪 API Gateway       │
                         │     (NGINX)           │
                         └──────────┬───────────┘
                                    │
          ┌─────────────────────────┼─────────────────────────┐
          │              │          │          │               │
   ┌──────▼──────┐ ┌────▼────┐ ┌───▼───┐ ┌───▼────┐ ┌───────▼───────┐
   │ 👤 User     │ │📦 Order │ │💳 Pay │ │🔔 Notif│ │📊 Reporting   │
   │ Service     │ │ Service │ │Service│ │Service │ │   Service     │
   │(Spring Boot)│ │(S.Boot) │ │(S.Boot│ │(Flask) │ │  (Flask)      │
   └──────┬──────┘ └────┬────┘ └───┬───┘ └───┬────┘ └───────┬───────┘
          │              │          │          │               │
   ┌──────▼──────┐ ┌────▼────┐ ┌───▼───┐     │        ┌──────▼──────┐
   │  PostgreSQL │ │PostgreSQL│ │Postgre│     │        │  PostgreSQL │
   │  (Users DB) │ │(OrdersDB)│ │(PayDB)│     │        │ (ReportsDB) │
   └─────────────┘ └─────────┘ └───────┘     │        └─────────────┘
```

## 🛠️ Technology Stack

| Component | Technology |
|-----------|-----------|
| **Java Services** | Spring Boot 3.2, Maven, JPA/Hibernate |
| **Python Services** | Flask, Flask-RESTful, SQLAlchemy |
| **API Gateway** | NGINX |
| **Database** | PostgreSQL 15 (per-service isolation) |
| **Containerization** | Docker, Docker Compose |
| **CI/CD** | GitHub Actions |
| **Testing** | JUnit 5, Mockito, pytest |
| **Code Quality** | Checkstyle, flake8, coverage reports |
| **Deployment** | Blue-Green + Rolling deployment |

## 🚀 Quick Start

### Prerequisites
- Docker & Docker Compose installed
- Git

### Run the entire platform
```bash
# Clone the repository
git clone <repo-url>
cd "Distributed Microservices Platform"

# Start all services
docker-compose up --build

# Services will be available at:
# API Gateway:         http://localhost:80
# User Service:        http://localhost:8081
# Order Service:       http://localhost:8082
# Payment Service:     http://localhost:8083
# Notification Service: http://localhost:5001
# Reporting Service:   http://localhost:5002
```

### Run individual services
```bash
# Java service (requires Java 17+ and Maven)
cd services/user-service
mvn spring-boot:run

# Python service
cd services/notification-service
pip install -r requirements.txt
python run.py
```

## 📁 Project Structure

```
Distributed Microservices Platform/
├── services/
│   ├── user-service/          # Java Spring Boot - Auth & User Management
│   ├── order-service/         # Java Spring Boot - Order Processing
│   ├── payment-service/       # Java Spring Boot - Payment Handling
│   ├── notification-service/  # Python Flask - Email/SMS Notifications
│   └── reporting-service/     # Python Flask - Analytics & Reporting
├── gateway/                   # NGINX API Gateway Configuration
├── scripts/                   # Deployment & Utility Scripts
├── .github/workflows/         # CI/CD Pipeline Definitions
├── docker-compose.yml         # Development Environment
├── docker-compose.staging.yml # Staging Environment
├── docker-compose.prod.yml    # Production Environment
└── docs/                      # Architecture Documentation
```

## 🔗 API Endpoints

### User Service (`/api/users`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users/register` | Register a new user |
| POST | `/api/users/login` | User login |
| GET | `/api/users/{id}` | Get user by ID |
| GET | `/api/users` | List all users |
| PUT | `/api/users/{id}` | Update user |
| DELETE | `/api/users/{id}` | Delete user |

### Order Service (`/api/orders`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/orders` | Create new order |
| GET | `/api/orders/{id}` | Get order by ID |
| GET | `/api/orders/user/{userId}` | Get orders by user |
| PUT | `/api/orders/{id}/status` | Update order status |
| GET | `/api/orders` | List all orders |

### Payment Service (`/api/payments`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/payments` | Process payment |
| GET | `/api/payments/{id}` | Get payment by ID |
| GET | `/api/payments/order/{orderId}` | Get payment by order |
| POST | `/api/payments/{id}/refund` | Refund payment |

### Notification Service (`/api/notifications`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/notifications/email` | Send email notification |
| POST | `/api/notifications/sms` | Send SMS notification |
| GET | `/api/notifications/{id}` | Get notification by ID |
| GET | `/api/notifications/user/{userId}` | Get user's notifications |

### Reporting Service (`/api/reports`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reports/dashboard` | Get dashboard summary |
| GET | `/api/reports/orders` | Order analytics |
| GET | `/api/reports/payments` | Payment analytics |
| GET | `/api/reports/users` | User analytics |

## 🧩 Design Patterns Used

| Pattern | Service | Purpose |
|---------|---------|---------|
| **Factory** | User Service | Create different user types (Admin, Customer, Vendor) |
| **Strategy** | Order Service | Process different order types (Standard, Express, Bulk) |
| **Strategy** | Payment Service | Handle different payment methods (Credit Card, PayPal, Bank) |
| **Builder** | Order Service | Construct complex order objects |
| **Observer** | Payment Service | Notify services on payment status changes |
| **Factory** | Notification Service | Create different notification channels |
| **Template Method** | Notification Service | Format messages for different channels |
| **Facade** | Reporting Service | Aggregate data from multiple services |
| **Repository** | All Java Services | Data access abstraction |

## 🧪 Testing

```bash
# Run all Java tests
cd services/user-service && mvn test
cd services/order-service && mvn test
cd services/payment-service && mvn test

# Run all Python tests
cd services/notification-service && pytest
cd services/reporting-service && pytest

# Run with coverage
cd services/user-service && mvn test jacoco:report
cd services/notification-service && pytest --cov=app
```

## 🔄 CI/CD Pipeline

```
Push to main
    │
    ├── 🔍 Lint & Static Analysis
    ├── 🧪 Run Unit Tests
    ├── 🧪 Run Integration Tests
    ├── 📊 Quality Gate (coverage ≥ 80%)
    ├── 🐳 Build Docker Images
    └── 🚀 Deploy
           ├── Dev → auto-deploy
           ├── Staging → auto-deploy + smoke tests
           └── Prod → manual approval + blue-green switch
```

## 🌍 Environments

| Environment | Purpose | Deployment |
|------------|---------|------------|
| **Development** | Feature testing | Auto on push |
| **Staging** | QA & integration testing | Auto on merge to main |
| **Production** | Live users | Manual approval + blue-green |

## 🚧 Zero-Downtime Deployment

```bash
# Blue-Green deployment
./scripts/deploy.sh blue-green

# Rolling deployment
./scripts/deploy.sh rolling

# Rollback
./scripts/deploy.sh rollback
```

## 📜 License

MIT License — see [LICENSE](LICENSE) for details.
