#!/bin/bash

echo "🚀 Starting WellCalm Microservices..."

# Colors
GREEN='\033[0;32m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Start Docker infrastructure
echo -e "${BLUE}📦 Starting Docker infrastructure (PostgreSQL + Kafka)...${NC}"
docker-compose up -d

# Wait for services to be healthy
echo -e "${BLUE}⏳ Waiting for infrastructure to be ready...${NC}"
sleep 15

# Build all services
echo -e "${BLUE}🔨 Building all services...${NC}"
mvn clean install -DskipTests

echo -e "${GREEN}✅ Infrastructure is ready!${NC}"
echo ""
echo "📊 Access points:"
echo "  - API Gateway:  http://localhost:8080"
echo "  - Kafka UI:     http://localhost:8090"
echo "  - PostgreSQL:   localhost:5433 (wellcalm/wellcalm_user/wellcalm_pass)"
echo ""
echo "🎯 To start services, open separate terminals and run:"
echo ""
echo "  Terminal 1: cd api-gateway && mvn spring-boot:run"
echo "  Terminal 2: cd auth-service && mvn spring-boot:run"
echo "  Terminal 3: cd core-service && mvn spring-boot:run"
echo "  Terminal 4: cd admin-service && mvn spring-boot:run"
echo "  Terminal 5: cd payment-service && mvn spring-boot:run"
echo "  Terminal 6: cd mail-service && mvn spring-boot:run"
echo "  Terminal 7: cd report-service && mvn spring-boot:run"
echo ""
echo "Or use: ./run-service.sh <service-name>"
