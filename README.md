# Hospital Appointment System

Run with Java 17, MySQL running locally.

Setup:

1. Create database:
   ```sql
   CREATE DATABASE hospital_app CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Update `src/main/resources/application.properties` with your MySQL user/password.
3. Build and run:
   ```bash
   ./mvnw spring-boot:run
   ```

Endpoints overview:

- Public search: `GET /api/public/doctors?spec=cardio`
- Auth:
  - Register patient: `POST /api/auth/register` JSON { username,email,password,fullName,phone,address }
  - Basic Auth for login (use browser, or Authorization header)
- Patient:
  - `GET /api/patient/appointments`
  - `POST /api/patient/appointments` JSON { doctorId, appointmentTime (ISO), notes }
- Doctor:
  - `GET /api/doctor/appointments`
  - `POST /api/doctor/appointments/{id}/status` JSON { status: APPROVED|DECLINED|COMPLETED }
  - `POST /api/doctor/availability` JSON { dayOfWeek,startTime,endTime }
- Admin:
  - `POST /api/admin/doctors` JSON { username,email,password,fullName,specialization,bio }
  - `GET /api/admin/doctors`
  - `DELETE /api/admin/doctors/{id}`

Frontend:

- Open `http://localhost:8080/index.html`.

Notes:

- Passwords are stored with BCrypt.
- For simplicity, this demo uses Basic Auth and minimal sessions. In production, consider JWT or session cookies with CSRF protection.

# Hospital-Management-