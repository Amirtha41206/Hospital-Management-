# Hospital Appointment Booking System

A comprehensive web-based hospital appointment booking system built with Java, MySQL, and modern web technologies.

## Features

### User Roles
- **Patients**: Register, search doctors, book appointments, view history
- **Doctors**: Manage appointments, update availability, patient records
- **Administrators**: Manage doctors/patients, monitor appointments, generate reports

### Core Functionality
- **Authentication & Authorization**: Secure login system with role-based access
- **Appointment Management**: Complete workflow from booking to completion
- **Doctor Search**: Find doctors by specialization and availability
- **Real-time Updates**: Dynamic status updates and notifications
- **Responsive Design**: Mobile-friendly interface
- **Data Security**: Encrypted passwords and secure sessions

## Technology Stack

### Backend
- **Java 11**: Core programming language
- **Servlets/JSP**: Web application framework
- **MySQL 8.0**: Database management system
- **HikariCP**: Connection pooling
- **Spring Security**: Password encryption
- **Jackson**: JSON processing
- **SLF4J + Logback**: Logging framework

### Frontend
- **HTML5**: Markup language
- **CSS3**: Styling with custom framework
- **JavaScript (ES6+)**: Client-side functionality
- **Font Awesome**: Icons
- **Responsive Design**: Mobile-first approach

### Development Tools
- **Maven**: Build automation and dependency management
- **Apache Tomcat**: Web server
- **Git**: Version control

## Project Structure

```
hospital-booking-system/
├── src/
│   ├── main/
│   │   ├── java/com/hospital/
│   │   │   ├── controller/          # Servlet controllers
│   │   │   ├── model/              # Data models
│   │   │   ├── dao/                # Data access objects
│   │   │   ├── service/            # Business logic services
│   │   │   └── util/               # Utility classes
│   │   ├── resources/              # Configuration files
│   │   └── webapp/
│   │       ├── WEB-INF/
│   │       │   ├── views/          # JSP pages
│   │       │   └── web.xml         # Web configuration
│   │       ├── css/                # Stylesheets
│   │       ├── js/                 # JavaScript files
│   │       └── images/             # Static images
├── database/                       # Database scripts
├── docs/                          # Documentation
└── pom.xml                        # Maven configuration
```

## Installation & Setup

### Prerequisites
- Java 11 or higher
- MySQL 8.0 or higher
- Apache Tomcat 9.0 or higher
- Maven 3.6 or higher

### Database Setup
1. Install MySQL and create a database:
```sql
CREATE DATABASE hospital_booking_system;
```

2. Run the database schema script:
```bash
mysql -u root -p hospital_booking_system < database/hospital_db_schema.sql
```

3. Update database credentials in `src/main/java/com/hospital/util/DatabaseUtil.java`:
```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/hospital_booking_system";
private static final String DB_USERNAME = "your_username";
private static final String DB_PASSWORD = "your_password";
```

### Application Setup
1. Clone the repository:
```bash
git clone <repository-url>
cd hospital-booking-system
```

2. Build the project:
```bash
mvn clean compile
```

3. Deploy to Tomcat:
```bash
mvn clean package
cp target/hospital-booking-system.war $TOMCAT_HOME/webapps/
```

4. Start Tomcat:
```bash
$TOMCAT_HOME/bin/startup.sh
```

5. Access the application:
```
http://localhost:8080/hospital-booking-system
```

## Default Accounts

### Administrator
- **Username**: admin
- **Password**: admin123
- **Access**: Full system management

### Demo Doctor Account
- **Username**: doctor1
- **Password**: doctor123
- **Specialization**: General Medicine

### Demo Patient Account
- **Username**: patient1
- **Password**: patient123

## Usage Guide

### For Patients
1. **Registration**: Create account with personal information
2. **Login**: Access patient dashboard
3. **Search Doctors**: Find doctors by specialization
4. **Book Appointment**: Select date/time and provide reason
5. **Manage Appointments**: View status and history

### For Doctors
1. **Login**: Access doctor dashboard
2. **View Appointments**: See pending and scheduled appointments
3. **Manage Requests**: Approve or decline appointment requests
4. **Update Availability**: Set working hours and availability
5. **Complete Appointments**: Add notes and prescriptions

### For Administrators
1. **Login**: Access admin dashboard
2. **Manage Doctors**: Add, update, or deactivate doctor accounts
3. **Monitor Patients**: View patient records and activity
4. **Appointment Oversight**: Monitor all appointments system-wide
5. **Generate Reports**: View analytics and system reports

## API Endpoints

### Authentication
- `POST /auth/login` - User login
- `POST /auth/register` - Patient registration
- `GET /auth/logout` - User logout

### Patient APIs
- `GET /patient/dashboard` - Patient dashboard
- `GET /patient/search-doctors` - Search doctors
- `POST /patient/book-appointment` - Book appointment
- `GET /patient/appointments` - View appointments

### Doctor APIs
- `GET /doctor/dashboard` - Doctor dashboard
- `GET /doctor/appointments` - View appointments
- `POST /doctor/approve-appointment` - Approve appointment
- `POST /doctor/decline-appointment` - Decline appointment

### Admin APIs
- `GET /admin/dashboard` - Admin dashboard
- `POST /admin/add-doctor` - Add new doctor
- `GET /admin/reports` - System reports

## Database Schema

### Key Tables
- **users**: Base user information for all roles
- **patients**: Patient-specific information
- **doctors**: Doctor profiles and specializations
- **appointments**: Appointment records with status tracking
- **specializations**: Medical specializations

### Relationships
- Users → Patients/Doctors (1:1)
- Doctors → Specializations (N:1)
- Appointments → Patients/Doctors (N:1)

## Security Features

- **Password Encryption**: BCrypt hashing
- **Session Management**: Secure session handling
- **Role-based Access**: URL protection by user role
- **Input Validation**: Server-side validation
- **SQL Injection Prevention**: Prepared statements
- **XSS Protection**: Output encoding

## Configuration

### Database Configuration
Update `DatabaseUtil.java` with your database settings.

### Application Properties
Modify `application.properties` for environment-specific settings.

### Logging Configuration
Customize `logback.xml` for logging preferences.

## Development

### Adding New Features
1. Create model classes in `com.hospital.model`
2. Implement DAO classes in `com.hospital.dao`
3. Add business logic in `com.hospital.service`
4. Create controllers in `com.hospital.controller`
5. Design JSP views in `WEB-INF/views`

### Code Style
- Follow Java naming conventions
- Use meaningful variable and method names
- Add proper documentation and comments
- Implement error handling and logging

## Testing

### Manual Testing
1. Test all user registration and login flows
2. Verify appointment booking workflow
3. Test role-based access controls
4. Validate data persistence and retrieval

### Test Scenarios
- Patient registration and profile management
- Doctor appointment management
- Admin system oversight
- Cross-browser compatibility
- Mobile responsiveness

## Deployment

### Production Deployment
1. Update database configuration for production
2. Configure SSL/HTTPS
3. Set up proper logging
4. Configure backup strategies
5. Monitor system performance

### Environment Variables
Set the following environment variables:
- `DB_URL`: Database connection URL
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password

## Troubleshooting

### Common Issues
1. **Database Connection**: Verify MySQL is running and credentials are correct
2. **Port Conflicts**: Ensure Tomcat port 8080 is available
3. **Build Errors**: Check Java and Maven versions
4. **Permission Issues**: Verify file permissions for Tomcat deployment

### Logs
Check application logs in:
- `logs/hospital-booking-system.log`
- `logs/hospital-booking-system-error.log`
- Tomcat logs in `$TOMCAT_HOME/logs/`

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation

## Changelog

### Version 1.0.0
- Initial release
- Core appointment booking functionality
- User management system
- Admin dashboard
- Responsive web interface

## Future Enhancements

- Email notifications
- SMS integration
- Payment processing
- Telemedicine features
- Mobile application
- Advanced reporting
- Multi-language support
- API for third-party integrations