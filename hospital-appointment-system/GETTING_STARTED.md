# Getting Started with Hospital Appointment System

Welcome! This guide will help you get the Hospital Appointment System up and running on your local machine.

## 🎯 What You'll Build

A fully functional hospital management system where:
- **Patients** can register, search for doctors, and book appointments
- **Doctors** can manage their schedule and approve/decline appointments
- **Admins** can oversee the entire system with analytics and user management

## ⏱️ Time Required

- **Quick Setup** (using script): ~5 minutes
- **Manual Setup**: ~15 minutes
- **First Login**: Immediate
- **Understanding the Code**: 1-2 hours

## 📋 Prerequisites Checklist

Before starting, make sure you have:

- [ ] **Java JDK 11+** installed
  ```bash
  java -version
  # Should show 11 or higher
  ```

- [ ] **Apache Maven** installed
  ```bash
  mvn -version
  # Should show Maven 3.6+
  ```

- [ ] **MySQL Server** installed and running
  ```bash
  mysql --version
  # MySQL should be accessible
  ```

- [ ] **Apache Tomcat 9+** downloaded and configured
  ```bash
  # Download from: https://tomcat.apache.org/download-90.cgi
  ```

## 🚀 Quick Start (Recommended)

### Step 1: Navigate to Project
```bash
cd hospital-appointment-system
```

### Step 2: Run Setup Script
```bash
./setup.sh
```

The script will:
- ✅ Check all prerequisites
- ✅ Create the MySQL database
- ✅ Configure database connections
- ✅ Build the application
- ✅ Generate the WAR file

### Step 3: Deploy to Tomcat
```bash
# Copy WAR to Tomcat
cp target/hospital-appointment-system.war /path/to/tomcat/webapps/

# Start Tomcat
cd /path/to/tomcat/bin
./startup.sh  # Linux/Mac
# OR
startup.bat   # Windows
```

### Step 4: Access Application
Open your browser and go to:
```
http://localhost:8080/hospital-appointment-system
```

**That's it!** 🎉

## 📚 Detailed Manual Setup

If the automated script doesn't work or you prefer manual setup:

### 1. Database Setup

#### Create Database
```bash
mysql -u root -p
```

Then in MySQL:
```sql
source /path/to/hospital-appointment-system/sql/schema.sql
```

Or directly:
```bash
mysql -u root -p < sql/schema.sql
```

#### Verify Database Creation
```sql
SHOW DATABASES;
USE hospital_appointment_db;
SHOW TABLES;
SELECT * FROM users;
```

You should see 5 default users (1 admin, 3 doctors, 1 patient).

### 2. Configure Database Connection

Edit `src/main/java/com/hospital/util/DatabaseConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/hospital_appointment_db";
private static final String USERNAME = "root";  // Your MySQL username
private static final String PASSWORD = "your_password";  // Your MySQL password
```

Also edit `src/main/webapp/WEB-INF/web.xml`:

```xml
<context-param>
    <param-name>db.password</param-name>
    <param-value>your_password</param-value>
</context-param>
```

### 3. Build the Application

```bash
mvn clean package
```

This will:
- Download dependencies
- Compile Java code
- Run tests (if any)
- Create WAR file in `target/` directory

### 4. Deploy to Tomcat

**Option A: Copy WAR File**
```bash
cp target/hospital-appointment-system.war $TOMCAT_HOME/webapps/
```

**Option B: Manual Deployment**
1. Extract WAR to `webapps/hospital-appointment-system/`
2. Restart Tomcat

**Option C: IDE Deployment**
- In Eclipse/IntelliJ: Configure Tomcat server and deploy

### 5. Start Tomcat

```bash
# Linux/Mac
$TOMCAT_HOME/bin/startup.sh

# Windows
%TOMCAT_HOME%\bin\startup.bat
```

### 6. Verify Deployment

Check Tomcat logs:
```bash
tail -f $TOMCAT_HOME/logs/catalina.out
```

Look for successful deployment messages.

## 🔑 First Login

### Access the Application
```
http://localhost:8080/hospital-appointment-system
```

### Try These Accounts

**Admin Login:**
```
Email: admin@hospital.com
Password: admin123
```
→ View system analytics, manage doctors/patients

**Doctor Login:**
```
Email: dr.smith@hospital.com
Password: doctor123
```
→ Manage appointments, update availability

**Patient Login:**
```
Email: patient@example.com
Password: patient123
```
→ Search doctors, book appointments

## 🎓 Learning Path

### For Beginners

1. **Start as Patient** (Easiest)
   - Register a new account
   - Search for doctors
   - Book an appointment
   - Check appointment status

2. **Switch to Doctor** (Intermediate)
   - Login as `dr.smith@hospital.com`
   - View pending appointments
   - Approve/decline appointments
   - Update availability

3. **Explore Admin** (Advanced)
   - Login as admin
   - View analytics dashboard
   - Add a new doctor
   - Monitor all appointments

### For Developers

1. **Understand Architecture**
   - Read [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md)
   - Review servlet mappings in `web.xml`
   - Examine DAO pattern implementation

2. **Explore Database**
   ```sql
   USE hospital_appointment_db;
   DESCRIBE users;
   DESCRIBE doctors;
   DESCRIBE patients;
   DESCRIBE appointments;
   ```

3. **Test APIs**
   - Open browser DevTools (F12)
   - Watch Network tab while using the app
   - See API calls and responses
   - Refer to [API_REFERENCE.md](API_REFERENCE.md)

4. **Modify & Extend**
   - Add a new field to patient profile
   - Create a new specialization
   - Customize the UI theme
   - Add email notifications

## 🧪 Testing the System

### Complete Workflow Test

**1. Create a New Patient Account**
- Go to login page
- Click "Register as Patient"
- Fill in details
- Login with new credentials

**2. Book an Appointment**
- Search for "Cardiology"
- Select "Dr. John Smith"
- Choose tomorrow's date
- Select time: 10:00
- Reason: "Regular checkup"
- Submit booking

**3. Review as Doctor**
- Logout
- Login as `dr.smith@hospital.com`
- See the new pending appointment
- Click "Review & Update"
- Approve with notes: "Please come fasting"

**4. Check as Patient**
- Logout
- Login with patient account
- Go to "My Appointments"
- See approved status with doctor's notes

**5. Monitor as Admin**
- Logout
- Login as admin
- View "Reports & Analytics"
- See updated statistics
- Check "All Appointments" tab

## 🔧 Customization

### Change Default Port

If Tomcat runs on a different port (e.g., 9090):
```
http://localhost:9090/hospital-appointment-system
```

### Change Application Context

To change URL from `/hospital-appointment-system` to `/hospital`:

1. Rename WAR file: `hospital.war`
2. Or configure in `META-INF/context.xml`

### Add New Specialization

**Via Database:**
```sql
INSERT INTO doctors (user_id, full_name, specialization, ...)
VALUES (..., 'Neurology', ...);
```

**Via Admin Panel:**
- Login as admin
- Go to "Manage Doctors"
- Click "Add New Doctor"
- Enter specialization

### Customize UI Theme

Edit `src/main/webapp/css/style.css`:

```css
/* Change primary color */
.btn-primary {
    background: linear-gradient(135deg, #FF6B6B 0%, #FF8E53 100%);
}

/* Change navbar color */
.navbar {
    background: #2C3E50;
}
```

## 📁 Directory Guide

```
hospital-appointment-system/
├── README.md              ← Start here for overview
├── QUICKSTART.md          ← Quick deployment guide
├── GETTING_STARTED.md     ← This file
├── PROJECT_SUMMARY.md     ← Architecture & stats
├── API_REFERENCE.md       ← API documentation
├── setup.sh               ← Automated setup
├── pom.xml                ← Maven configuration
├── sql/schema.sql         ← Database schema
└── src/
    └── main/
        ├── java/          ← Backend code
        └── webapp/        ← Frontend code
```

## ❓ Common Questions

### Q: Database connection failed?
**A:** Check if MySQL is running:
```bash
sudo systemctl status mysql
# OR
sudo service mysql status
```

### Q: Port 8080 already in use?
**A:** Change Tomcat port in `$TOMCAT_HOME/conf/server.xml`

### Q: Changes not reflecting?
**A:** 
1. Clean and rebuild: `mvn clean package`
2. Delete old deployment from Tomcat webapps
3. Redeploy fresh WAR file
4. Restart Tomcat

### Q: Password not working?
**A:** 
- Passwords are case-sensitive
- Default passwords are in lowercase
- Check database for user existence

### Q: How to reset database?
**A:**
```bash
mysql -u root -p < sql/schema.sql
```
This will drop and recreate the database.

## 🐛 Troubleshooting

### Issue: 404 Not Found
**Solution:**
- Check if WAR is deployed: `ls $TOMCAT_HOME/webapps/`
- Verify Tomcat is running: `ps aux | grep tomcat`
- Check logs: `tail -f $TOMCAT_HOME/logs/catalina.out`

### Issue: Login Fails
**Solution:**
- Verify database has users: `SELECT * FROM users;`
- Check password in code matches database
- Clear browser cache/cookies

### Issue: Blank Dashboard
**Solution:**
- Check browser console (F12) for JavaScript errors
- Verify session is active
- Check servlet mappings

## 📞 Getting Help

1. **Check Documentation**
   - [README.md](README.md) - Full documentation
   - [API_REFERENCE.md](API_REFERENCE.md) - API details
   - [PROJECT_SUMMARY.md](PROJECT_SUMMARY.md) - Architecture

2. **Debug Steps**
   - Check Tomcat logs
   - Check browser console
   - Check MySQL is running
   - Verify all prerequisites

3. **Community**
   - Create an issue in the repository
   - Check existing issues
   - Contact maintainers

## 🎯 Next Steps

Once you have the system running:

1. ✅ **Explore Features**: Try all three user roles
2. ✅ **Read Code**: Understand the architecture
3. ✅ **Customize**: Change colors, add features
4. ✅ **Extend**: Add new functionality
5. ✅ **Deploy**: Put it on a server

## 🎉 Success Checklist

You've successfully set up the system when:

- [ ] Application is accessible at the URL
- [ ] Can login as admin, doctor, and patient
- [ ] Can register a new patient
- [ ] Can search and view doctors
- [ ] Can book an appointment
- [ ] Can approve/decline appointment as doctor
- [ ] Can view analytics as admin

---

**Congratulations on setting up your Hospital Appointment System!** 🏥

For detailed information, refer to:
- [README.md](README.md) - Complete documentation
- [QUICKSTART.md](QUICKSTART.md) - Quick deployment
- [API_REFERENCE.md](API_REFERENCE.md) - API documentation

**Happy Coding!** 💻
