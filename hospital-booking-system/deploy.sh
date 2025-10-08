#!/bin/bash

# Hospital Booking System Deployment Script

set -e

echo "🏥 Hospital Booking System Deployment Script"
echo "============================================="

# Configuration
PROJECT_NAME="hospital-booking-system"
TOMCAT_HOME=${TOMCAT_HOME:-"/opt/tomcat"}
MYSQL_HOST=${MYSQL_HOST:-"localhost"}
MYSQL_PORT=${MYSQL_PORT:-"3306"}
MYSQL_DATABASE=${MYSQL_DATABASE:-"hospital_booking_system"}
MYSQL_USER=${MYSQL_USER:-"root"}
MYSQL_PASSWORD=${MYSQL_PASSWORD:-"password"}

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Functions
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

check_prerequisites() {
    log_info "Checking prerequisites..."
    
    # Check Java
    if ! command -v java &> /dev/null; then
        log_error "Java is not installed or not in PATH"
        exit 1
    fi
    
    # Check Maven
    if ! command -v mvn &> /dev/null; then
        log_error "Maven is not installed or not in PATH"
        exit 1
    fi
    
    # Check MySQL
    if ! command -v mysql &> /dev/null; then
        log_warning "MySQL client not found. Database operations may fail."
    fi
    
    # Check Tomcat
    if [ ! -d "$TOMCAT_HOME" ]; then
        log_error "Tomcat not found at $TOMCAT_HOME"
        exit 1
    fi
    
    log_success "Prerequisites check completed"
}

setup_database() {
    log_info "Setting up database..."
    
    # Test database connection
    if mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -p"$MYSQL_PASSWORD" -e "SELECT 1;" &> /dev/null; then
        log_success "Database connection successful"
        
        # Create database if it doesn't exist
        mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -p"$MYSQL_PASSWORD" -e "CREATE DATABASE IF NOT EXISTS $MYSQL_DATABASE;"
        
        # Run schema script
        if [ -f "database/hospital_db_schema.sql" ]; then
            log_info "Running database schema script..."
            mysql -h "$MYSQL_HOST" -P "$MYSQL_PORT" -u "$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE" < database/hospital_db_schema.sql
            log_success "Database schema created successfully"
        else
            log_warning "Database schema file not found"
        fi
    else
        log_error "Failed to connect to database"
        exit 1
    fi
}

build_application() {
    log_info "Building application..."
    
    # Clean and compile
    mvn clean compile
    if [ $? -eq 0 ]; then
        log_success "Compilation successful"
    else
        log_error "Compilation failed"
        exit 1
    fi
    
    # Package WAR file
    mvn package -DskipTests
    if [ $? -eq 0 ]; then
        log_success "WAR file created successfully"
    else
        log_error "WAR packaging failed"
        exit 1
    fi
}

deploy_application() {
    log_info "Deploying application to Tomcat..."
    
    # Stop Tomcat
    if [ -f "$TOMCAT_HOME/bin/shutdown.sh" ]; then
        log_info "Stopping Tomcat..."
        "$TOMCAT_HOME/bin/shutdown.sh" || true
        sleep 5
    fi
    
    # Remove old deployment
    if [ -d "$TOMCAT_HOME/webapps/hospital" ]; then
        log_info "Removing old deployment..."
        rm -rf "$TOMCAT_HOME/webapps/hospital"
    fi
    
    if [ -f "$TOMCAT_HOME/webapps/hospital.war" ]; then
        rm -f "$TOMCAT_HOME/webapps/hospital.war"
    fi
    
    # Copy new WAR file
    if [ -f "target/$PROJECT_NAME.war" ]; then
        log_info "Copying WAR file to Tomcat..."
        cp "target/$PROJECT_NAME.war" "$TOMCAT_HOME/webapps/hospital.war"
        log_success "WAR file deployed"
    else
        log_error "WAR file not found"
        exit 1
    fi
    
    # Create logs directory
    mkdir -p logs
    
    # Start Tomcat
    log_info "Starting Tomcat..."
    "$TOMCAT_HOME/bin/startup.sh"
    
    log_success "Tomcat started"
}

verify_deployment() {
    log_info "Verifying deployment..."
    
    # Wait for application to start
    sleep 10
    
    # Check if application is accessible
    local max_attempts=30
    local attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        if curl -f -s "http://localhost:8080/hospital/" > /dev/null; then
            log_success "Application is accessible"
            return 0
        fi
        
        log_info "Waiting for application to start... (attempt $attempt/$max_attempts)"
        sleep 5
        ((attempt++))
    done
    
    log_error "Application failed to start or is not accessible"
    return 1
}

show_deployment_info() {
    log_success "Deployment completed successfully!"
    echo ""
    echo "🌐 Application URLs:"
    echo "   Main Application: http://localhost:8080/hospital/"
    echo "   Login Page:      http://localhost:8080/hospital/auth/login"
    echo "   Registration:    http://localhost:8080/hospital/auth/register"
    echo ""
    echo "👥 Default Accounts:"
    echo "   Admin:    admin / admin123"
    echo "   Doctor:   doctor / doctor123"
    echo "   Patient:  patient / patient123"
    echo ""
    echo "📁 Important Directories:"
    echo "   Tomcat Home:     $TOMCAT_HOME"
    echo "   Application:     $TOMCAT_HOME/webapps/hospital/"
    echo "   Logs:           $TOMCAT_HOME/logs/"
    echo "   App Logs:       $(pwd)/logs/"
    echo ""
    echo "🔧 Management Commands:"
    echo "   Start Tomcat:    $TOMCAT_HOME/bin/startup.sh"
    echo "   Stop Tomcat:     $TOMCAT_HOME/bin/shutdown.sh"
    echo "   View Logs:       tail -f $TOMCAT_HOME/logs/catalina.out"
}

# Main deployment process
main() {
    echo "Starting deployment process..."
    echo ""
    
    check_prerequisites
    setup_database
    build_application
    deploy_application
    
    if verify_deployment; then
        show_deployment_info
    else
        log_error "Deployment verification failed"
        exit 1
    fi
}

# Handle command line arguments
case "${1:-deploy}" in
    "deploy")
        main
        ;;
    "build")
        check_prerequisites
        build_application
        ;;
    "database")
        setup_database
        ;;
    "verify")
        verify_deployment
        ;;
    "help")
        echo "Usage: $0 [command]"
        echo ""
        echo "Commands:"
        echo "  deploy    - Full deployment (default)"
        echo "  build     - Build application only"
        echo "  database  - Setup database only"
        echo "  verify    - Verify deployment"
        echo "  help      - Show this help"
        ;;
    *)
        log_error "Unknown command: $1"
        echo "Use '$0 help' for usage information"
        exit 1
        ;;
esac