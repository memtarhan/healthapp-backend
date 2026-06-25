# WellCalm Microservices Architecture

Modern, scalable microservices architecture for WellCalm - Online Therapy & Consultation Platform

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    API GATEWAY (Port 8080)                    │
│              Spring Cloud Gateway + JWT Auth                  │
└─────────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
┌───────▼────────┐  ┌──────▼──────┐  ┌────────▼─────────┐
│  AUTH SERVICE  │  │ CORE SERVICE │  │  ADMIN SERVICE   │
│   (Port 8081)  │  │ (Port 8082)  │  │   (Port 8083)    │
├────────────────┤  ├──────────────┤  ├──────────────────┤
│ - Login        │  │ - Appointments│  │ - User Mgmt     │
│ - Register     │  │ - Packages    │  │ - Approval      │
│ - JWT          │  │ - Video Call  │  │ - Content CMS   │
│ - User Profile │  │ - Sessions    │  │ - Analytics     │
└────────────────┘  └──────────────┘  └──────────────────┘
        │                   │                   │
        └───────────────────┼───────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
┌───────▼────────┐  ┌──────▼──────┐  ┌────────▼─────────┐
│ PAYMENT SERVICE│  │ MAIL SERVICE │  │ REPORT SERVICE   │
│   (Port 8084)  │  │ (Port 8085)  │  │   (Port 8086)    │
├────────────────┤  ├──────────────┤  ├──────────────────┤
│ - PayTR       │  │ - AWS SES    │  │ - Session Stats  │
│ - Invoicing   │  │ - Templates  │  │ - Revenue        │
│ - Refunds     │  │ - Queue      │  │ - PDF Export     │
└────────────────┘  └──────────────┘  └──────────────────┘
                            │
        ┌───────────────────┴───────────────────┐
        │                                       │
┌───────▼────────┐                   ┌─────────▼────────┐
│     KAFKA      │                   │   PostgreSQL     │
│  Message Bus   │                   │  (Shared DB)     │
│  (Port 9092)   │                   │  (Port 5432)     │
└────────────────┘                   └──────────────────┘
```

## 📦 Services

### 1. **API Gateway** (Port 8080)
- **Tech:** Spring Cloud Gateway
- **Role:** Entry point, routing, CORS, load balancing
- **Routes:**
  - `/api/auth/**` → Auth Service
  - `/api/appointments/**`, `/api/packages/**`, `/api/video-call/**` → Core Service
  - `/api/admin/**` → Admin Service
  - `/api/payment/**` → Payment Service
  - `/api/reports/**` → Report Service

### 2. **Auth Service** (Port 8081)
- **Responsibility:** Authentication & User Management
- **Features:**
  - JWT-based authentication
  - User registration (patient only)
  - Login/Logout
  - Profile management
  - Role-based access control
- **Events Published:**
  - `UserRegisteredEvent`

### 3. **Core Service** (Port 8082)
- **Responsibility:** Core Business Logic
- **Features:**
  - Appointment management
  - Session packages (CRUD)
  - Session credit system
  - Video call tracking & duration
  - WebSocket signaling
  - Psychologist availability
- **Events Published:**
  - `AppointmentCreatedEvent`
  - `SessionCompletedEvent`
- **Events Consumed:**
  - `PaymentCompletedEvent` (add session credits)

### 4. **Admin Service** (Port 8083)
- **Responsibility:** Admin Panel
- **Features:**
  - User management (list, edit, ban)
  - Psychologist approval system
  - Content management (blog, FAQ)
  - System settings
  - Statistics dashboard
- **Events Consumed:**
  - All events (for monitoring)

### 5. **Payment Service** (Port 8084)
- **Responsibility:** Payment Processing
- **Features:**
  - PayTR integration
  - Package purchase flow
  - Invoice generation
  - Refund processing
  - Payment history
- **Events Published:**
  - `PaymentCompletedEvent`
- **Saga Orchestration:**
  - Purchase Package Saga (Payment → Credit Addition → Notification)

### 6. **Mail Service** (Port 8085)
- **Responsibility:** Email Notifications
- **Features:**
  - AWS SES integration
  - Email templates (Thymeleaf)
  - Queue-based sending
  - Welcome emails
  - Appointment reminders
  - Payment confirmations
- **Events Consumed:**
  - `UserRegisteredEvent`
  - `AppointmentCreatedEvent`
  - `PaymentCompletedEvent`

### 7. **Report Service** (Port 8086)
- **Responsibility:** Analytics & Reporting
- **Features:**
  - Session statistics
  - Revenue reports
  - User analytics
  - PDF export
  - Dashboard metrics
- **Events Consumed:**
  - `SessionCompletedEvent`
  - `PaymentCompletedEvent`

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- PostgreSQL (or use Docker)

### 1. Start Infrastructure

```bash
cd wellcalm-microservices
docker-compose up -d
```

This starts:
- PostgreSQL (port 5432)
- Kafka (port 9092)
- Zookeeper (port 2181)
- Kafka UI (port 8090)

### 2. Build All Services

```bash
mvn clean install
```

### 3. Start Services (Development)

**Terminal 1 - API Gateway:**
```bash
cd api-gateway
mvn spring-boot:run
```

**Terminal 2 - Auth Service:**
```bash
cd auth-service
mvn spring-boot:run
```

**Terminal 3 - Core Service:**
```bash
cd core-service
mvn spring-boot:run
```

**Terminal 4 - Admin Service:**
```bash
cd admin-service
mvn spring-boot:run
```

**Terminal 5 - Payment Service:**
```bash
cd payment-service
mvn spring-boot:run
```

**Terminal 6 - Mail Service:**
```bash
cd mail-service
mvn spring-boot:run
```

**Terminal 7 - Report Service:**
```bash
cd report-service
mvn spring-boot:run
```

### 4. Access Services

- **API Gateway:** http://localhost:8080
- **Auth Service:** http://localhost:8081/actuator/health
- **Core Service:** http://localhost:8082/actuator/health
- **Admin Service:** http://localhost:8083/actuator/health
- **Payment Service:** http://localhost:8084/actuator/health
- **Mail Service:** http://localhost:8085/actuator/health
- **Report Service:** http://localhost:8086/actuator/health
- **Kafka UI:** http://localhost:8090

## 🎯 Kafka Topics

| Topic | Producer | Consumer | Purpose |
|-------|----------|----------|---------|
| `user-registered` | Auth Service | Mail Service | Welcome email |
| `appointment-created` | Core Service | Mail Service | Appointment notification |
| `payment-completed` | Payment Service | Core Service, Mail Service | Credit addition, confirmation email |
| `session-completed` | Core Service | Report Service | Analytics |

## 🔐 Security

### JWT Authentication
- **Secret:** Configured in `auth-service/application.yml`
- **Expiration:** 24 hours
- **Algorithm:** HS256

### API Gateway Authentication
- Public endpoints: `/api/auth/login`, `/api/auth/register`
- Protected endpoints: All others (require JWT token)

### CORS Configuration
- Allowed origins: localhost:5173, localhost:3000, 192.168.1.21:5173
- Allowed methods: GET, POST, PUT, DELETE, OPTIONS, PATCH
- Allow credentials: true

## 🗄️ Database

### Shared PostgreSQL Database
- **Database:** `wellcalm`
- **URL:** `jdbc:postgresql://localhost:5433/wellcalm`
- **User:** `wellcalm_user` (Docker) or `gurkanaydin` (Local)

### Tables
All services share the same database with these main tables:
- `users` - All users (patients, psychologists, admins)
- `patients` - Patient profiles
- `psychologists` - Psychologist profiles
- `appointments` - Appointments & sessions
- `session_packages` - Package definitions
- `user_session_credits` - User session balances
- `package_purchases` - Purchase history
- `availabilities` - Psychologist availability

## 📊 Monitoring

### Health Checks
Each service exposes `/actuator/health`:
- http://localhost:8081/actuator/health
- http://localhost:8082/actuator/health
- etc.

### Kafka Monitoring
- Kafka UI: http://localhost:8090
- Topics, messages, consumer groups

## 🔄 Saga Pattern

### Purchase Package Saga

```
1. User initiates package purchase
   ↓
2. Payment Service: Process payment (PayTR)
   ↓
3. [SUCCESS] Publish PaymentCompletedEvent
   ↓
4. Core Service: Add session credits
   ↓
5. Mail Service: Send confirmation email
   ↓
6. Report Service: Update analytics
```

**Compensation (if step fails):**
- Step 2 fails → Return error to user
- Step 4 fails → Refund payment, publish PaymentFailedEvent
- Step 5 fails → Retry 3 times, then log

## 🛠️ Development

### Adding New Service

1. Create module directory
2. Add to parent `pom.xml`
3. Create `pom.xml`, `Application.java`, `application.yml`
4. Add route to API Gateway
5. Register with Kafka if needed

### Environment Variables

**Auth Service:**
- `JWT_SECRET` - JWT signing key

**Payment Service:**
- `PAYTR_MERCHANT_ID`
- `PAYTR_MERCHANT_KEY`
- `PAYTR_MERCHANT_SALT`

**Mail Service:**
- `AWS_REGION`
- `AWS_ACCESS_KEY_ID`
- `AWS_SECRET_ACCESS_KEY`
- `AWS_SES_FROM_EMAIL`

## 📝 API Documentation

### Example API Calls

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@wellcalm.com","password":"password123"}'
```

**Get Packages (with JWT):**
```bash
curl http://localhost:8080/api/packages \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Purchase Package:**
```bash
curl -X POST http://localhost:8080/api/payment/purchase \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"packageId":1}'
```

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific service tests
cd auth-service && mvn test
```

## 📦 Deployment

### Production Build

```bash
mvn clean package -DskipTests
```

### Docker Images (Future)

```bash
# Build all service images
./build-docker-images.sh

# Deploy with Kubernetes
kubectl apply -f k8s/
```

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open Pull Request

## 📄 License

Copyright © 2024 WellCalm. All rights reserved.

---

**Version:** 1.0.0
**Last Updated:** January 2026
**Status:** 🚧 Active Development
