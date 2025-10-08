# Hospital Appointment Booking System

A comprehensive web-based Hospital Appointment Booking System with role-based access control for Admin, Doctors, and Patients.

## Features

### 🔐 User Roles & Authentication
- **Admin**: Full system management capabilities
- **Doctor**: Manage appointments and availability
- **Patient**: Search doctors and book appointments
- Secure password hashing with BCrypt
- Session-based authentication

### 👨‍⚕️ Doctor Features
- Login and profile management
- View all assigned appointments
- Approve or decline appointment requests
- Update availability timings
- Add notes to appointments

### 👥 Patient Features
- Patient registration and login
- Search doctors by specialization
- Book appointments with selected doctors
- View appointment history
- Track appointment status (Pending, Approved, Declined, Completed)

### 👔 Admin Features
- Manage doctor details (add, update, remove)
- Manage patient records
- Monitor all appointments across the system
- View reports and analytics dashboard
- Track appointment statistics by status

### 📅 Appointment Management
- Schedule appointments with doctors
- Track appointment status workflow
- Store detailed appointment records
- Status transitions: Pending → Approved/Declined → Completed

## Technology Stack

- **Backend**: Java Servlets & JSP
- **Database**: MySQL 8.0
- **Frontend**: HTML5, CSS3, JavaScript (Vanilla)
- **Build Tool**: Maven
- **Server**: Apache Tomcat 9.x or higher
- **Libraries**:
  - BCrypt for password hashing
  - Gson for JSON processing
  - MySQL Connector/J for database connectivity

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java Development Kit (JDK)**: Version 11 or higher
- **Apache Maven**: Version 3.6 or higher
- **MySQL Server**: Version 8.0 or higher
- **Apache Tomcat**: Version 9.0 or higher
- **Git** (optional, for version control)

## Installation & Setup

### 1. Clone or Download the Project

```bash
git clone <repository-url>
cd hospital-appointment-system
```

### 2. Database Setup

#### Step 1: Start MySQL Server

Make sure your MySQL server is running on `localhost:3306`.

#### Step 2: Create Database and Tables

```bash
mysql -u root -p < sql/schema.sql
```

Or manually:

1. Login to MySQL:
```bash
mysql -u root -p
```

2. Execute the schema file:
```sql
source /path/to/hospital-appointment-system/sql/schema.sql
```

#### Step 3: Configure Database Connection

Edit the database credentials in two places:

**File 1**: `src/main/java/com/hospital/util/DatabaseConnection.java`
```java
private static final String URL = "jdbc:mysql://localhost:3306/hospital_appointment_db";
private static final String USERNAME = "root";
private static final String PASSWORD = "your_password";
```

**File 2**: `src/main/webapp/WEB-INF/web.xml`
```xml
<context-param>
    <param-name>db.password</param-name>
    <param-value>your_password</param-value>
</context-param>
```

### 3. Build the Project

Navigate to the project root directory and run:

```bash
mvn clean package
```

This will:
- Download all dependencies
- Compile the Java source code
- Create a WAR file in the `target/` directory

### 4. Deploy to Tomcat

#### Option A: Manual Deployment

1. Copy the generated WAR file:
```bash
cp target/hospital-appointment-system.war /path/to/tomcat/webapps/
```

2. Start Tomcat:
```bash
cd /path/to/tomcat/bin
./startup.sh  # On Linux/Mac
startup.bat   # On Windows
```

3. Tomcat will automatically extract and deploy the application

#### Option B: Using Maven Tomcat Plugin

Add to `pom.xml` (if not already present):

```xml
<plugin>
    <groupId>org.apache.tomcat.maven</groupId>
    <artifactId>tomcat7-maven-plugin</artifactId>
    <version>2.2</version>
    <configuration>
        <url>http://localhost:8080/manager/text</url>
        <server>TomcatServer</server>
        <path>/hospital-appointment-system</path>
    </configuration>
</plugin>
```

Then deploy:
```bash
mvn tomcat7:deploy
```

### 5. Access the Application

Open your web browser and navigate to:

```
http://localhost:8080/hospital-appointment-system
```

You will be redirected to the login page.

## Default Login Credentials

The system comes with pre-configured demo accounts:

### Admin Account
- **Email**: admin@hospital.com
- **Password**: admin123

### Doctor Accounts
- **Email**: dr.smith@hospital.com
- **Password**: doctor123
- **Specialization**: Cardiology

- **Email**: dr.jones@hospital.com
- **Password**: doctor123
- **Specialization**: Dermatology

- **Email**: dr.kumar@hospital.com
- **Password**: doctor123
- **Specialization**: Orthopedics

### Patient Account
- **Email**: patient@example.com
- **Password**: patient123

## Project Structure

```
hospital-appointment-system/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── hospital/
│       │           ├── dao/           # Data Access Objects
│       │           │   ├── AdminDAO.java
│       │           │   ├── AppointmentDAO.java
│       │           │   ├── DoctorDAO.java
│       │           │   ├── PatientDAO.java
│       │           │   └── UserDAO.java
│       │           ├── model/         # Entity Models
│       │           │   ├── Admin.java
│       │           │   ├── Appointment.java
│       │           │   ├── Doctor.java
│       │           │   ├── Patient.java
│       │           │   └── User.java
│       │           ├── servlet/       # HTTP Servlets
│       │           │   ├── AdminAppointmentsServlet.java
│       │           │   ├── AdminDoctorsServlet.java
│       │           │   ├── AdminPatientsServlet.java
│       │           │   ├── AdminReportsServlet.java
│       │           │   ├── BookAppointmentServlet.java
│       │           │   ├── DoctorAppointmentsServlet.java
│       │           │   ├── DoctorProfileServlet.java
│       │           │   ├── LoginServlet.java
│       │           │   ├── LogoutServlet.java
│       │           │   ├── PatientAppointmentsServlet.java
│       │           │   ├── RegisterPatientServlet.java
│       │           │   ├── SearchDoctorsServlet.java
│       │           │   ├── SpecializationsServlet.java
│       │           │   ├── UpdateAppointmentStatusServlet.java
│       │           │   └── UpdateDoctorAvailabilityServlet.java
│       │           └── util/          # Utility Classes
│       │               ├── DatabaseConnection.java
│       │               └── PasswordUtil.java
│       └── webapp/
│           ├── css/
│           │   └── style.css
│           ├── js/
│           │   ├── admin.js
│           │   ├── doctor.js
│           │   └── patient.js
│           ├── WEB-INF/
│           │   └── web.xml
│           ├── admin-dashboard.html
│           ├── doctor-dashboard.html
│           ├── login.html
│           ├── patient-dashboard.html
│           └── register.html
├── sql/
│   └── schema.sql
├── pom.xml
└── README.md
```

## Use Case: Booking an Appointment

### Patient Journey

1. **Registration**: New patient registers with personal details
2. **Login**: Patient logs in with email and password
3. **Search**: Patient searches for doctors by specialization
4. **Book**: Patient selects a doctor and books an appointment
   - Selects date and time
   - Provides reason for visit
   - Appointment status: PENDING
5. **Notification**: System marks appointment as pending

### Doctor Journey

1. **Login**: Doctor logs in to their dashboard
2. **Review**: Doctor views all pending appointments
3. **Decision**: Doctor reviews patient details and:
   - Approves the appointment, OR
   - Declines the appointment
4. **Notes**: Doctor can add notes to the appointment
5. **Complete**: After consultation, doctor marks as COMPLETED

### Admin Journey

1. **Login**: Admin logs in to admin dashboard
2. **Monitor**: Admin views all appointments in the system
3. **Reports**: Admin analyzes system statistics
4. **Manage**: Admin can add/remove doctors and view patient records

## API Endpoints

### Authentication
- `POST /login` - User login
- `GET/POST /logout` - User logout
- `POST /register` - Patient registration

### Patient APIs
- `GET /api/specializations` - Get all specializations
- `GET /api/doctors/search?specialization={spec}` - Search doctors
- `POST /api/appointments/book` - Book appointment
- `GET /api/patient/appointments` - Get patient appointments

### Doctor APIs
- `GET /api/doctor/profile` - Get doctor profile
- `GET /api/doctor/appointments` - Get doctor appointments
- `POST /api/doctor/update-availability` - Update availability
- `POST /api/appointments/update-status` - Update appointment status

### Admin APIs
- `GET /api/admin/reports` - Get system reports
- `GET /api/admin/doctors` - Get all doctors
- `POST /api/admin/doctors` - Add new doctor
- `DELETE /api/admin/doctors` - Delete doctor
- `GET /api/admin/patients` - Get all patients
- `DELETE /api/admin/patients` - Delete patient
- `GET /api/admin/appointments` - Get all appointments

## Database Schema

### Users Table
- Stores common authentication data for all user types
- Fields: user_id, email, password_hash, role

### Doctors Table
- Stores doctor-specific information
- Fields: doctor_id, user_id, full_name, specialization, qualification, phone, availability_start, availability_end, status

### Patients Table
- Stores patient-specific information
- Fields: patient_id, user_id, full_name, age, gender, phone, address

### Appointments Table
- Stores appointment records
- Fields: appointment_id, patient_id, doctor_id, appointment_date, appointment_time, status, reason, notes

### Admin Table
- Stores admin information
- Fields: admin_id, user_id, full_name, phone

## Security Features

1. **Password Security**
   - BCrypt hashing with salt
   - Minimum password length: 6 characters
   - Passwords never stored in plain text

2. **Session Management**
   - HTTP session-based authentication
   - Session timeout: 30 minutes
   - Role-based access control

3. **SQL Injection Prevention**
   - Prepared statements for all database queries
   - Input validation on server side

4. **Authorization**
   - Role-based access to servlets
   - Unauthorized access returns empty data or error

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Check if MySQL server is running
   - Verify database credentials in `DatabaseConnection.java`
   - Ensure database `hospital_appointment_db` exists

2. **404 Error on Application Access**
   - Verify Tomcat is running
   - Check if WAR file is deployed in webapps directory
   - Verify context path in URL

3. **Login Fails**
   - Ensure database is populated with default users
   - Check if password hashing is working correctly
   - Verify BCrypt library is included in dependencies

4. **Appointments Not Showing**
   - Check browser console for JavaScript errors
   - Verify servlet mappings in web.xml
   - Check if session is active

## Future Enhancements

- Email notifications for appointment status changes
- SMS integration for appointment reminders
- Payment gateway integration
- Advanced search filters
- Medical records management
- Prescription management
- Video consultation feature
- Mobile app development
- Multi-language support

## Support

For issues, questions, or contributions:
- Create an issue in the repository
- Contact: admin@hospital.com

## License

This project is developed for educational purposes.

---

**Developed with ❤️ for better healthcare management**
