#!/bin/bash

# Hospital Appointment System - Setup Script

echo "================================================"
echo "Hospital Appointment System - Setup Script"
echo "================================================"
echo ""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_info() {
    echo -e "${YELLOW}ℹ $1${NC}"
}

# Check Java
echo "Checking prerequisites..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -ge 11 ]; then
        print_success "Java $JAVA_VERSION detected"
    else
        print_error "Java 11 or higher is required"
        exit 1
    fi
else
    print_error "Java is not installed"
    exit 1
fi

# Check Maven
if command -v mvn &> /dev/null; then
    print_success "Maven detected"
else
    print_error "Maven is not installed"
    exit 1
fi

# Check MySQL
if command -v mysql &> /dev/null; then
    print_success "MySQL detected"
else
    print_error "MySQL is not installed"
    exit 1
fi

echo ""
echo "================================================"
echo "Step 1: Database Setup"
echo "================================================"
echo ""

read -p "Enter MySQL root password: " -s MYSQL_PASSWORD
echo ""

# Create database
print_info "Creating database and tables..."
mysql -u root -p"$MYSQL_PASSWORD" < sql/schema.sql

if [ $? -eq 0 ]; then
    print_success "Database created successfully"
else
    print_error "Failed to create database"
    exit 1
fi

echo ""
echo "================================================"
echo "Step 2: Configure Database Connection"
echo "================================================"
echo ""

read -p "Enter MySQL username [root]: " DB_USER
DB_USER=${DB_USER:-root}

read -p "Enter MySQL password: " -s DB_PASSWORD
echo ""

# Update DatabaseConnection.java
print_info "Updating database configuration..."
sed -i "s/private static final String USERNAME = \"root\";/private static final String USERNAME = \"$DB_USER\";/" src/main/java/com/hospital/util/DatabaseConnection.java
sed -i "s/private static final String PASSWORD = \"password\";/private static final String PASSWORD = \"$DB_PASSWORD\";/" src/main/java/com/hospital/util/DatabaseConnection.java

# Update web.xml
sed -i "s/<param-value>password<\/param-value>/<param-value>$DB_PASSWORD<\/param-value>/" src/main/webapp/WEB-INF/web.xml

print_success "Database configuration updated"

echo ""
echo "================================================"
echo "Step 3: Build Application"
echo "================================================"
echo ""

print_info "Building application with Maven..."
mvn clean package

if [ $? -eq 0 ]; then
    print_success "Build successful"
else
    print_error "Build failed"
    exit 1
fi

echo ""
echo "================================================"
echo "Setup Complete!"
echo "================================================"
echo ""
print_success "Application WAR file created: target/hospital-appointment-system.war"
echo ""
echo "Next Steps:"
echo "1. Deploy the WAR file to Tomcat webapps directory"
echo "2. Start Tomcat server"
echo "3. Access the application at: http://localhost:8080/hospital-appointment-system"
echo ""
echo "Default Login Credentials:"
echo "  Admin:  admin@hospital.com / admin123"
echo "  Doctor: dr.smith@hospital.com / doctor123"
echo "  Patient: patient@example.com / patient123"
echo ""
print_info "See README.md for detailed documentation"
echo ""
