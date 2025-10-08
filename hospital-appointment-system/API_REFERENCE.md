# API Reference Guide

Complete reference for all API endpoints in the Hospital Appointment System.

## Base URL

```
http://localhost:8080/hospital-appointment-system
```

## Authentication Endpoints

### Login
**POST** `/login`

Authenticates user and creates session.

**Parameters:**
- `email` (string, required): User email
- `password` (string, required): User password

**Response:**
- Success: Redirects to role-specific dashboard
- Failure: Redirects to `login.html?error=message`

**Example:**
```javascript
fetch('/login', {
    method: 'POST',
    body: new URLSearchParams({
        email: 'patient@example.com',
        password: 'patient123'
    })
});
```

---

### Logout
**GET/POST** `/logout`

Invalidates user session.

**Response:** Redirects to `login.html`

---

### Register Patient
**POST** `/register`

Registers a new patient account.

**Parameters:**
- `email` (string, required)
- `password` (string, required, min 6 chars)
- `fullName` (string, required)
- `age` (integer, required)
- `gender` (string, required): MALE/FEMALE/OTHER
- `phone` (string, required)
- `address` (string, optional)

**Response:**
- Success: Redirects to `login.html?success=message`
- Failure: Redirects to `register.html?error=message`

---

## Patient APIs

### Get Specializations
**GET** `/api/specializations`

Retrieves all available doctor specializations.

**Authorization:** None (public)

**Response:**
```json
[
    "Cardiology",
    "Dermatology",
    "Orthopedics"
]
```

---

### Search Doctors
**GET** `/api/doctors/search`

Search doctors by specialization or get all doctors.

**Parameters:**
- `specialization` (string, optional): Filter by specialization

**Response:**
```json
[
    {
        "doctorId": 1,
        "userId": 2,
        "fullName": "Dr. John Smith",
        "specialization": "Cardiology",
        "qualification": "MD, FACC",
        "phone": "9876543210",
        "availabilityStart": "09:00:00",
        "availabilityEnd": "17:00:00",
        "status": "ACTIVE",
        "email": "dr.smith@hospital.com"
    }
]
```

---

### Book Appointment
**POST** `/api/appointments/book`

Books a new appointment (requires patient login).

**Authorization:** Patient session required

**Parameters:**
- `doctorId` (integer, required)
- `appointmentDate` (date, required): YYYY-MM-DD
- `appointmentTime` (time, required): HH:MM
- `reason` (string, required): Reason for visit

**Response:**
```json
{
    "success": true,
    "message": "Appointment booked successfully",
    "appointmentId": 123
}
```

**Error Response:**
```json
{
    "success": false,
    "message": "Error message"
}
```

---

### Get Patient Appointments
**GET** `/api/patient/appointments`

Retrieves all appointments for logged-in patient.

**Authorization:** Patient session required

**Response:**
```json
[
    {
        "appointmentId": 1,
        "patientId": 5,
        "doctorId": 1,
        "appointmentDate": "2025-10-15",
        "appointmentTime": "10:00:00",
        "status": "PENDING",
        "reason": "Regular checkup",
        "notes": null,
        "patientName": "John Doe",
        "doctorName": "Dr. John Smith",
        "doctorSpecialization": "Cardiology"
    }
]
```

---

## Doctor APIs

### Get Doctor Profile
**GET** `/api/doctor/profile`

Retrieves logged-in doctor's profile information.

**Authorization:** Doctor session required

**Response:**
```json
{
    "doctorId": 1,
    "userId": 2,
    "fullName": "Dr. John Smith",
    "specialization": "Cardiology",
    "qualification": "MD, FACC",
    "phone": "9876543210",
    "availabilityStart": "09:00:00",
    "availabilityEnd": "17:00:00",
    "status": "ACTIVE",
    "email": "dr.smith@hospital.com"
}
```

---

### Get Doctor Appointments
**GET** `/api/doctor/appointments`

Retrieves all appointments assigned to logged-in doctor.

**Authorization:** Doctor session required

**Response:** Same format as patient appointments

---

### Update Appointment Status
**POST** `/api/appointments/update-status`

Updates appointment status and adds notes.

**Authorization:** Doctor or Admin session required

**Parameters:**
- `appointmentId` (integer, required)
- `status` (string, required): APPROVED/DECLINED/COMPLETED
- `notes` (string, optional): Doctor's notes

**Response:**
```json
{
    "success": true,
    "message": "Appointment status updated successfully"
}
```

---

### Update Doctor Availability
**POST** `/api/doctor/update-availability`

Updates doctor's availability timings.

**Authorization:** Doctor session required

**Parameters:**
- `startTime` (time, required): HH:MM
- `endTime` (time, required): HH:MM

**Response:**
```json
{
    "success": true,
    "message": "Availability updated successfully"
}
```

---

## Admin APIs

### Get System Reports
**GET** `/api/admin/reports`

Retrieves system-wide statistics and analytics.

**Authorization:** Admin session required

**Response:**
```json
{
    "totalDoctors": 10,
    "totalPatients": 50,
    "totalAppointments": 100,
    "pendingAppointments": 15,
    "approvedAppointments": 60,
    "declinedAppointments": 10,
    "completedAppointments": 15
}
```

---

### Get All Doctors
**GET** `/api/admin/doctors`

Retrieves all doctors in the system.

**Authorization:** Admin session required

**Response:** Array of doctor objects

---

### Add Doctor
**POST** `/api/admin/doctors`

Adds a new doctor to the system.

**Authorization:** Admin session required

**Parameters:**
- `email` (string, required)
- `password` (string, required, min 6 chars)
- `fullName` (string, required)
- `specialization` (string, required)
- `qualification` (string, required)
- `phone` (string, required)
- `startTime` (time, required): HH:MM
- `endTime` (time, required): HH:MM

**Response:**
```json
{
    "success": true,
    "message": "Doctor added successfully",
    "doctorId": 10
}
```

---

### Delete Doctor
**DELETE** `/api/admin/doctors?doctorId={id}`

Deletes a doctor from the system.

**Authorization:** Admin session required

**Parameters:**
- `doctorId` (integer, required, query param)

**Response:**
```json
{
    "success": true,
    "message": "Doctor deleted successfully"
}
```

---

### Get All Patients
**GET** `/api/admin/patients`

Retrieves all patients in the system.

**Authorization:** Admin session required

**Response:** Array of patient objects

---

### Delete Patient
**DELETE** `/api/admin/patients?patientId={id}`

Deletes a patient from the system.

**Authorization:** Admin session required

**Parameters:**
- `patientId` (integer, required, query param)

**Response:**
```json
{
    "success": true,
    "message": "Patient deleted successfully"
}
```

---

### Get All Appointments
**GET** `/api/admin/appointments`

Retrieves all appointments in the system.

**Authorization:** Admin session required

**Response:** Array of appointment objects

---

## Session Management

### Session Attributes

When a user logs in, the following attributes are set in the session:

**For all users:**
- `userId`: User ID
- `email`: User email
- `role`: User role (ADMIN/DOCTOR/PATIENT)
- `fullName`: User's full name

**For Patients:**
- `patientId`: Patient ID

**For Doctors:**
- `doctorId`: Doctor ID

**For Admins:**
- `adminId`: Admin ID

### Session Timeout

Sessions expire after 30 minutes of inactivity.

---

## Error Handling

All API endpoints return JSON responses with the following format:

**Success:**
```json
{
    "success": true,
    "message": "Operation successful",
    "data": { }  // Optional
}
```

**Error:**
```json
{
    "success": false,
    "message": "Error description"
}
```

---

## HTTP Status Codes

- `200 OK`: Successful request
- `302 Found`: Redirect (for form submissions)
- `401 Unauthorized`: Session expired or unauthorized
- `404 Not Found`: Endpoint not found
- `500 Internal Server Error`: Server error

---

## CORS & Content Type

All JSON APIs return:
```
Content-Type: application/json; charset=UTF-8
```

Form submissions expect:
```
Content-Type: application/x-www-form-urlencoded
```

---

## Example Usage (JavaScript)

### Fetch Doctor List
```javascript
async function fetchDoctors() {
    const response = await fetch('/api/doctors/search');
    const doctors = await response.json();
    console.log(doctors);
}
```

### Book Appointment
```javascript
async function bookAppointment(doctorId, date, time, reason) {
    const response = await fetch('/api/appointments/book', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: new URLSearchParams({
            doctorId: doctorId,
            appointmentDate: date,
            appointmentTime: time,
            reason: reason
        })
    });
    
    const result = await response.json();
    
    if (result.success) {
        alert('Appointment booked!');
    } else {
        alert('Error: ' + result.message);
    }
}
```

### Update Appointment Status
```javascript
async function approveAppointment(appointmentId, notes) {
    const response = await fetch('/api/appointments/update-status', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/x-www-form-urlencoded',
        },
        body: new URLSearchParams({
            appointmentId: appointmentId,
            status: 'APPROVED',
            notes: notes
        })
    });
    
    const result = await response.json();
    return result;
}
```

---

## Testing with cURL

### Login
```bash
curl -X POST http://localhost:8080/hospital-appointment-system/login \
  -d "email=patient@example.com&password=patient123" \
  -c cookies.txt
```

### Get Doctors (with session)
```bash
curl http://localhost:8080/hospital-appointment-system/api/doctors/search \
  -b cookies.txt
```

### Book Appointment
```bash
curl -X POST http://localhost:8080/hospital-appointment-system/api/appointments/book \
  -d "doctorId=1&appointmentDate=2025-10-15&appointmentTime=10:00&reason=Checkup" \
  -b cookies.txt
```

---

## Rate Limiting

Currently, no rate limiting is implemented. For production:
- Consider implementing rate limiting
- Add request throttling
- Monitor for abuse

---

## Security Notes

1. All sensitive operations require active session
2. Role-based authorization is enforced
3. SQL injection prevented via PreparedStatements
4. Passwords are hashed with BCrypt
5. Session cookies are HTTP-only (configure in Tomcat)

---

For more information, see [README.md](README.md)
