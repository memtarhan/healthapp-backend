#!/bin/bash

SERVICE=$1

if [ -z "$SERVICE" ]; then
    echo "Usage: ./run-service.sh <service-name>"
    echo ""
    echo "Available services:"
    echo "  - api-gateway"
    echo "  - auth-service"
    echo "  - core-service"
    echo "  - admin-service"
    echo "  - payment-service"
    echo "  - mail-service"
    echo "  - report-service"
    exit 1
fi

if [ ! -d "$SERVICE" ]; then
    echo "❌ Service '$SERVICE' not found!"
    exit 1
fi

echo "🚀 Starting $SERVICE..."
cd "$SERVICE" && mvn spring-boot:run
