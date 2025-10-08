# Quick Start Guide

Get your Hospital Appointment System up and running in 5 minutes!

## Prerequisites Checklist

- [ ] Java 11+ installed
- [ ] Maven installed
- [ ] MySQL Server running
- [ ] Apache Tomcat 9+ installed

## Quick Setup (Linux/Mac)

### 1. Run the automated setup script:

```bash
cd hospital-appointment-system
./setup.sh
```

The script will:
- Check prerequisites
- Create the database
- Configure connections
- Build the application

### 2. Deploy to Tomcat:

```bash
cp target/hospital-appointment-system.war /path/to/tomcat/webapps/
```

### 3. Start Tomcat:

```bash
cd /path/to/tomcat/bin
./startup.sh
```

### 4. Access the application:

Open browser: `http://localhost:8080/hospital-appointment-system`

## Manual Setup (Windows/All Platforms)

### 1. Create Database

```bash
mysql -u root -p < sql/schema.sql
```

### 2. Configure Database Connection

Edit `src/main/java/com/hospital/util/DatabaseConnection.java`:

```java
private static final String USERNAME = "root";
private static final String PASSWORD = "your_password";
```

### 3. Build Application

```bash
mvn clean package
```

### 4. Deploy

Copy `target/hospital-appointment-system.war` to Tomcat's `webapps/` folder.

### 5. Start Tomcat

```bash
# Windows
cd C:\path\to\tomcat\bin
startup.bat

# Linux/Mac
cd /path/to/tomcat/bin
./startup.sh
```

## Default Test Accounts

### Admin Dashboard
```
Email: admin@hospital.com
Password: admin123
```

**Features**: Manage doctors, patients, view all appointments, analytics

### Doctor Dashboard
```
Email: dr.smith@hospital.com
Password: doctor123
```

**Features**: View appointments, approve/decline, update availability

### Patient Portal
```
Email: patient@example.com
Password: patient123
```

**Features**: Search doctors, book appointments, view history

## New Patient Registration

1. Go to login page
2. Click "Register as Patient"
3. Fill in the registration form
4. Login with your credentials

## Testing the Complete Workflow

### Step 1: Login as Patient
- Go to `http://localhost:8080/hospital-appointment-system`
- Login with `patient@example.com / patient123`

### Step 2: Book Appointment
- Click on "Search Doctors" tab
- Select a specialization (e.g., Cardiology)
- Click "Book Appointment" on Dr. John Smith
- Fill in appointment details
- Submit booking (Status: PENDING)

### Step 3: Login as Doctor
- Logout and login with `dr.smith@hospital.com / doctor123`
- Click "Appointments" tab
- See the pending appointment
- Click "Review & Update"
- Approve or decline the appointment

### Step 4: Login as Admin
- Logout and login with `admin@hospital.com / admin123`
- View "Reports & Analytics" for system overview
- Go to "All Appointments" to see all bookings
- Go to "Manage Doctors" to add new doctors

## Troubleshooting

### Cannot connect to database
```bash
# Check MySQL is running
sudo systemctl status mysql

# Restart MySQL
sudo systemctl restart mysql
```

### Application not accessible
```bash
# Check Tomcat logs
tail -f /path/to/tomcat/logs/catalina.out

# Verify deployment
ls /path/to/tomcat/webapps/hospital-appointment-system
```

### Login fails
- Verify database was created: `mysql -u root -p -e "SHOW DATABASES;"`
- Check if tables exist: `mysql -u root -p hospital_appointment_db -e "SHOW TABLES;"`
- Verify default users: `mysql -u root -p hospital_appointment_db -e "SELECT * FROM users;"`

## Port Configuration

If Tomcat runs on a different port, access the application at:
```
http://localhost:PORT/hospital-appointment-system
```

## Next Steps

- Read the full [README.md](README.md) for detailed documentation
- Customize the application for your needs
- Add more doctors through the Admin dashboard
- Register new patients

## Support

For issues or questions, refer to the main [README.md](README.md) documentation.

---

**Happy Healthcare Management! 🏥**
