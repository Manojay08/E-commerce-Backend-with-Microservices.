#!/bin/bash

# E-Commerce Platform Setup Script
# This script automates the initial setup of the e-commerce platform

set -e  # Exit on error

echo "=================================="
echo "E-Commerce Platform Setup"
echo "=================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check if running on macOS or Linux
OS="$(uname -s)"
case "${OS}" in
    Linux*)     MACHINE=Linux;;
    Darwin*)    MACHINE=Mac;;
    *)          MACHINE="UNKNOWN:${OS}"
esac

echo "Detected OS: ${MACHINE}"
echo ""

# Function to check if a command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to print status
print_status() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓${NC} $2"
    else
        echo -e "${RED}✗${NC} $2"
    fi
}

# Check prerequisites
echo "Checking prerequisites..."
echo ""

# Check Java
if command_exists java; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d. -f1)
    if [ "$JAVA_VERSION" -ge 17 ]; then
        print_status 0 "Java $JAVA_VERSION found"
    else
        print_status 1 "Java 17 or higher required (found Java $JAVA_VERSION)"
        echo "Install Java 17: https://adoptium.net/"
        exit 1
    fi
else
    print_status 1 "Java not found"
    echo "Install Java 17: https://adoptium.net/"
    exit 1
fi

# Check Maven
if command_exists mvn; then
    print_status 0 "Maven found"
else
    print_status 1 "Maven not found"
    echo "Install Maven: https://maven.apache.org/install.html"
    exit 1
fi

# Check Node.js
if command_exists node; then
    NODE_VERSION=$(node -v | cut -d'v' -f2 | cut -d'.' -f1)
    if [ "$NODE_VERSION" -ge 18 ]; then
        print_status 0 "Node.js $NODE_VERSION found"
    else
        print_status 1 "Node.js 18 or higher required (found $NODE_VERSION)"
        exit 1
    fi
else
    print_status 1 "Node.js not found"
    echo "Install Node.js: https://nodejs.org/"
    exit 1
fi

# Check Docker
if command_exists docker; then
    print_status 0 "Docker found"
else
    print_status 1 "Docker not found"
    echo "Install Docker: https://docs.docker.com/get-docker/"
    exit 1
fi

# Check Docker Compose
if command_exists docker-compose || docker compose version >/dev/null 2>&1; then
    print_status 0 "Docker Compose found"
else
    print_status 1 "Docker Compose not found"
    exit 1
fi

echo ""
echo -e "${GREEN}All prerequisites met!${NC}"
echo ""

# Create .env file if it doesn't exist
if [ ! -f .env ]; then
    echo "Creating .env file from template..."
    cp .env.example .env
    echo -e "${YELLOW}⚠ Please edit .env file with your configuration (especially Stripe keys)${NC}"
    echo ""
fi

# Ask user what they want to do
echo "What would you like to do?"
echo "1) Setup infrastructure only (MySQL, Elasticsearch, Redis)"
echo "2) Setup and run backend services"
echo "3) Setup and run frontend"
echo "4) Full setup (All of the above)"
echo "5) Exit"
echo ""
read -p "Enter your choice (1-5): " choice

case $choice in
    1)
        echo ""
        echo "Starting infrastructure services..."
        docker-compose up -d mysql elasticsearch redis
        echo ""
        echo -e "${GREEN}Infrastructure services started!${NC}"
        echo "Check status with: docker-compose ps"
        ;;
    2)
        echo ""
        echo "Starting infrastructure services..."
        docker-compose up -d mysql elasticsearch redis
        
        echo "Waiting for services to be ready (30 seconds)..."
        sleep 30
        
        echo ""
        echo "Building backend services (this may take 5-10 minutes)..."
        cd backend
        mvn clean install -DskipTests
        cd ..
        
        echo ""
        echo "Starting backend services..."
        docker-compose up -d discovery-service api-gateway product-service cart-service order-service user-service
        
        echo ""
        echo -e "${GREEN}Backend services started!${NC}"
        echo "API Gateway: http://localhost:8080"
        echo "Eureka Dashboard: http://localhost:8761"
        ;;
    3)
        echo ""
        echo "Setting up frontend..."
        cd frontend/ecommerce-ui
        
        if [ ! -d "node_modules" ]; then
            echo "Installing dependencies..."
            npm install
        fi
        
        echo ""
        echo "Starting frontend development server..."
        npm run dev
        ;;
    4)
        echo ""
        echo "Full setup starting..."
        
        # Start infrastructure
        echo "1/5 Starting infrastructure..."
        docker-compose up -d mysql elasticsearch redis
        
        # Wait for services
        echo "2/5 Waiting for services to initialize (30 seconds)..."
        sleep 30
        
        # Build backend
        echo "3/5 Building backend services..."
        cd backend
        mvn clean install -DskipTests
        cd ..
        
        # Start backend
        echo "4/5 Starting backend services..."
        docker-compose up -d discovery-service api-gateway product-service cart-service order-service user-service
        
        # Setup frontend
        echo "5/5 Setting up frontend..."
        cd frontend/ecommerce-ui
        if [ ! -d "node_modules" ]; then
            npm install
        fi
        cd ../..
        
        echo ""
        echo -e "${GREEN}✓ Full setup complete!${NC}"
        echo ""
        echo "Services are running:"
        echo "  • Frontend: http://localhost:3000 (run 'npm run dev' in frontend/ecommerce-ui)"
        echo "  • API Gateway: http://localhost:8080"
        echo "  • Eureka Dashboard: http://localhost:8761"
        echo "  • Swagger UI: http://localhost:8081/swagger-ui.html"
        echo ""
        echo "Next steps:"
        echo "  1. Edit .env file with your Stripe API keys"
        echo "  2. Run 'cd frontend/ecommerce-ui && npm run dev' to start the frontend"
        echo "  3. Visit http://localhost:3000"
        echo ""
        ;;
    5)
        echo "Exiting..."
        exit 0
        ;;
    *)
        echo "Invalid choice"
        exit 1
        ;;
esac

echo ""
echo "Useful commands:"
echo "  • Check service logs: docker-compose logs -f <service-name>"
echo "  • Stop all services: docker-compose down"
echo "  • Restart a service: docker-compose restart <service-name>"
echo "  • View running containers: docker-compose ps"
echo ""
echo -e "${GREEN}Setup complete!${NC}"
