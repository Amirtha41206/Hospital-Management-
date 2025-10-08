<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Patient Dashboard - Hospital Booking System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</head>
<body>
    <!-- Header -->
    <header class="header">
        <div class="container-fluid">
            <nav class="navbar">
                <a href="${pageContext.request.contextPath}/patient/dashboard" class="navbar-brand">
                    <i class="fas fa-hospital"></i> Hospital Booking System
                </a>
                <ul class="navbar-nav">
                    <li>
                        <span class="nav-link">
                            <i class="fas fa-user"></i> Welcome, ${patient.user.firstName}!
                        </span>
                    </li>
                    <li><a href="${pageContext.request.contextPath}/auth/logout" class="nav-link">
                        <i class="fas fa-sign-out-alt"></i> Logout
                    </a></li>
                </ul>
            </nav>
        </div>
    </header>

    <div class="container-fluid">
        <div class="row">
            <!-- Sidebar -->
            <div class="col-2">
                <div class="sidebar">
                    <ul class="sidebar-nav">
                        <li>
                            <a href="${pageContext.request.contextPath}/patient/dashboard" class="active">
                                <i class="fas fa-tachometer-alt"></i> Dashboard
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/patient/search-doctors">
                                <i class="fas fa-search"></i> Search Doctors
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/patient/appointments">
                                <i class="fas fa-calendar-check"></i> My Appointments
                            </a>
                        </li>
                        <li>
                            <a href="${pageContext.request.contextPath}/patient/profile">
                                <i class="fas fa-user-edit"></i> My Profile
                            </a>
                        </li>
                    </ul>
                </div>
            </div>

            <!-- Main Content -->
            <div class="col-10">
                <main class="main-content">
                    <!-- Page Header -->
                    <div class="content-wrapper">
                        <div class="d-flex justify-content-between align-items-center mb-4">
                            <div>
                                <h1>Patient Dashboard</h1>
                                <p class="text-muted">Welcome back, ${patient.user.firstName} ${patient.user.lastName}</p>
                            </div>
                            <div>
                                <a href="${pageContext.request.contextPath}/patient/search-doctors" class="btn btn-primary">
                                    <i class="fas fa-plus"></i> Book New Appointment
                                </a>
                            </div>
                        </div>

                        <!-- Statistics Cards -->
                        <div class="row mb-4">
                            <div class="col-3">
                                <div class="stat-card warning">
                                    <div class="stat-number">${pendingCount}</div>
                                    <div class="stat-label">Pending Appointments</div>
                                </div>
                            </div>
                            <div class="col-3">
                                <div class="stat-card success">
                                    <div class="stat-number">${approvedCount}</div>
                                    <div class="stat-label">Approved Appointments</div>
                                </div>
                            </div>
                            <div class="col-3">
                                <div class="stat-card info">
                                    <div class="stat-number">${completedCount}</div>
                                    <div class="stat-label">Completed Appointments</div>
                                </div>
                            </div>
                            <div class="col-3">
                                <div class="stat-card primary">
                                    <div class="stat-number">${pendingCount + approvedCount + completedCount}</div>
                                    <div class="stat-label">Total Appointments</div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Recent Appointments -->
                    <div class="content-wrapper">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h3><i class="fas fa-calendar-alt"></i> Recent Appointments</h3>
                            <a href="${pageContext.request.contextPath}/patient/appointments" class="btn btn-outline-primary btn-sm">
                                View All
                            </a>
                        </div>

                        <c:choose>
                            <c:when test="${empty recentAppointments}">
                                <div class="text-center p-4">
                                    <i class="fas fa-calendar-times fa-3x text-muted mb-3"></i>
                                    <h5 class="text-muted">No appointments yet</h5>
                                    <p class="text-muted">Book your first appointment with our qualified doctors</p>
                                    <a href="${pageContext.request.contextPath}/patient/search-doctors" class="btn btn-primary">
                                        <i class="fas fa-search"></i> Find Doctors
                                    </a>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="table-responsive">
                                    <table class="table table-hover">
                                        <thead>
                                            <tr>
                                                <th>Date & Time</th>
                                                <th>Doctor</th>
                                                <th>Specialization</th>
                                                <th>Status</th>
                                                <th>Actions</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="appointment" items="${recentAppointments}">
                                                <tr>
                                                    <td>
                                                        <div>
                                                            <strong>
                                                                <fmt:formatDate value="${appointment.appointmentDate}" pattern="MMM dd, yyyy"/>
                                                            </strong>
                                                        </div>
                                                        <small class="text-muted">
                                                            <fmt:formatDate value="${appointment.appointmentTime}" pattern="hh:mm a"/>
                                                        </small>
                                                    </td>
                                                    <td>
                                                        <div>
                                                            <strong>Dr. ${appointment.doctor.user.firstName} ${appointment.doctor.user.lastName}</strong>
                                                        </div>
                                                        <small class="text-muted">${appointment.doctor.user.email}</small>
                                                    </td>
                                                    <td>
                                                        <span class="badge badge-info">
                                                            ${appointment.doctor.specialization.name}
                                                        </span>
                                                    </td>
                                                    <td>
                                                        <c:choose>
                                                            <c:when test="${appointment.status == 'PENDING'}">
                                                                <span class="badge badge-warning">
                                                                    <i class="fas fa-clock"></i> Pending
                                                                </span>
                                                            </c:when>
                                                            <c:when test="${appointment.status == 'APPROVED'}">
                                                                <span class="badge badge-success">
                                                                    <i class="fas fa-check"></i> Approved
                                                                </span>
                                                            </c:when>
                                                            <c:when test="${appointment.status == 'DECLINED'}">
                                                                <span class="badge badge-danger">
                                                                    <i class="fas fa-times"></i> Declined
                                                                </span>
                                                            </c:when>
                                                            <c:when test="${appointment.status == 'COMPLETED'}">
                                                                <span class="badge badge-info">
                                                                    <i class="fas fa-check-circle"></i> Completed
                                                                </span>
                                                            </c:when>
                                                            <c:when test="${appointment.status == 'CANCELLED'}">
                                                                <span class="badge badge-secondary">
                                                                    <i class="fas fa-ban"></i> Cancelled
                                                                </span>
                                                            </c:when>
                                                        </c:choose>
                                                    </td>
                                                    <td>
                                                        <c:if test="${appointment.status == 'PENDING' || appointment.status == 'APPROVED'}">
                                                            <button class="btn btn-sm btn-danger" 
                                                                    onclick="cancelAppointment(${appointment.id})">
                                                                <i class="fas fa-times"></i> Cancel
                                                            </button>
                                                        </c:if>
                                                        <c:if test="${appointment.status == 'COMPLETED'}">
                                                            <button class="btn btn-sm btn-info" 
                                                                    onclick="viewPrescription(${appointment.id})">
                                                                <i class="fas fa-file-medical"></i> View Details
                                                            </button>
                                                        </c:if>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <!-- Quick Actions -->
                    <div class="content-wrapper">
                        <h3><i class="fas fa-bolt"></i> Quick Actions</h3>
                        <div class="row">
                            <div class="col-3">
                                <div class="card text-center">
                                    <div class="card-body">
                                        <i class="fas fa-search fa-2x text-primary mb-3"></i>
                                        <h6>Find Doctors</h6>
                                        <p class="text-muted">Search for doctors by specialization</p>
                                        <a href="${pageContext.request.contextPath}/patient/search-doctors" class="btn btn-primary btn-sm">
                                            Search Now
                                        </a>
                                    </div>
                                </div>
                            </div>
                            <div class="col-3">
                                <div class="card text-center">
                                    <div class="card-body">
                                        <i class="fas fa-calendar-plus fa-2x text-success mb-3"></i>
                                        <h6>Book Appointment</h6>
                                        <p class="text-muted">Schedule a new appointment</p>
                                        <a href="${pageContext.request.contextPath}/patient/search-doctors" class="btn btn-success btn-sm">
                                            Book Now
                                        </a>
                                    </div>
                                </div>
                            </div>
                            <div class="col-3">
                                <div class="card text-center">
                                    <div class="card-body">
                                        <i class="fas fa-history fa-2x text-info mb-3"></i>
                                        <h6>Appointment History</h6>
                                        <p class="text-muted">View all your appointments</p>
                                        <a href="${pageContext.request.contextPath}/patient/appointments" class="btn btn-info btn-sm">
                                            View History
                                        </a>
                                    </div>
                                </div>
                            </div>
                            <div class="col-3">
                                <div class="card text-center">
                                    <div class="card-body">
                                        <i class="fas fa-user-edit fa-2x text-warning mb-3"></i>
                                        <h6>Update Profile</h6>
                                        <p class="text-muted">Manage your personal information</p>
                                        <a href="${pageContext.request.contextPath}/patient/profile" class="btn btn-warning btn-sm">
                                            Edit Profile
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </main>
            </div>
        </div>
    </div>

    <!-- Scripts -->
    <script src="${pageContext.request.contextPath}/js/main.js"></script>
    <script>
        function cancelAppointment(appointmentId) {
            if (confirm('Are you sure you want to cancel this appointment?')) {
                const formData = new FormData();
                formData.append('appointmentId', appointmentId);
                
                fetch('${pageContext.request.contextPath}/patient/cancel-appointment', {
                    method: 'POST',
                    body: formData,
                    headers: {
                        'X-Requested-With': 'XMLHttpRequest'
                    }
                })
                .then(response => response.json())
                .then(data => {
                    if (data.success) {
                        HospitalApp.showAlert('success', data.message);
                        setTimeout(() => window.location.reload(), 1500);
                    } else {
                        HospitalApp.showAlert('danger', data.message);
                    }
                })
                .catch(error => {
                    console.error('Error:', error);
                    HospitalApp.showAlert('danger', 'An error occurred while cancelling the appointment.');
                });
            }
        }

        function viewPrescription(appointmentId) {
            // Implementation for viewing prescription details
            window.location.href = '${pageContext.request.contextPath}/patient/appointment-details?id=' + appointmentId;
        }
    </script>
</body>
</html>