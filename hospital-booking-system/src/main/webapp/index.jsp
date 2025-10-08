<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Hospital Appointment Booking System</title>
    <link rel="stylesheet" href="css/main.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</head>
<body>
    <!-- Header -->
    <header class="header">
        <div class="container">
            <nav class="navbar">
                <a href="index.jsp" class="navbar-brand">
                    <i class="fas fa-hospital"></i> Hospital Booking System
                </a>
                <ul class="navbar-nav">
                    <li><a href="auth/login" class="nav-link">Login</a></li>
                    <li><a href="auth/register" class="nav-link">Register</a></li>
                </ul>
            </nav>
        </div>
    </header>

    <!-- Main Content -->
    <main class="main-content">
        <div class="container">
            <!-- Hero Section -->
            <section class="hero text-center mb-5">
                <div class="content-wrapper">
                    <h1 class="mb-4">Welcome to Hospital Appointment Booking System</h1>
                    <p class="lead mb-4">
                        Book appointments with qualified doctors, manage your medical records, 
                        and get the healthcare you deserve - all in one convenient platform.
                    </p>
                    <div class="row">
                        <div class="col-4">
                            <a href="auth/register" class="btn btn-primary btn-lg">
                                <i class="fas fa-user-plus"></i> Register as Patient
                            </a>
                        </div>
                        <div class="col-4">
                            <a href="auth/login" class="btn btn-outline-primary btn-lg">
                                <i class="fas fa-sign-in-alt"></i> Login
                            </a>
                        </div>
                        <div class="col-4">
                            <a href="#features" class="btn btn-secondary btn-lg">
                                <i class="fas fa-info-circle"></i> Learn More
                            </a>
                        </div>
                    </div>
                </div>
            </section>

            <!-- Features Section -->
            <section id="features" class="mb-5">
                <div class="content-wrapper">
                    <h2 class="text-center mb-4">Our Features</h2>
                    <div class="row">
                        <div class="col-4">
                            <div class="card text-center">
                                <div class="card-body">
                                    <i class="fas fa-calendar-check fa-3x text-primary mb-3"></i>
                                    <h5 class="card-title">Easy Appointment Booking</h5>
                                    <p class="card-text">
                                        Search for doctors by specialization and book appointments 
                                        at your convenience with real-time availability.
                                    </p>
                                </div>
                            </div>
                        </div>
                        <div class="col-4">
                            <div class="card text-center">
                                <div class="card-body">
                                    <i class="fas fa-user-md fa-3x text-success mb-3"></i>
                                    <h5 class="card-title">Qualified Doctors</h5>
                                    <p class="card-text">
                                        Access to experienced and qualified doctors across 
                                        various specializations for comprehensive healthcare.
                                    </p>
                                </div>
                            </div>
                        </div>
                        <div class="col-4">
                            <div class="card text-center">
                                <div class="card-body">
                                    <i class="fas fa-file-medical fa-3x text-info mb-3"></i>
                                    <h5 class="card-title">Medical Records</h5>
                                    <p class="card-text">
                                        Keep track of your medical history, prescriptions, 
                                        and appointment records in one secure place.
                                    </p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </section>

            <!-- How It Works Section -->
            <section class="mb-5">
                <div class="content-wrapper">
                    <h2 class="text-center mb-4">How It Works</h2>
                    <div class="row">
                        <div class="col-3">
                            <div class="text-center">
                                <div class="stat-card primary">
                                    <div class="stat-number">1</div>
                                    <div class="stat-label">Register</div>
                                </div>
                                <p class="mt-3">Create your patient account with basic information</p>
                            </div>
                        </div>
                        <div class="col-3">
                            <div class="text-center">
                                <div class="stat-card success">
                                    <div class="stat-number">2</div>
                                    <div class="stat-label">Search</div>
                                </div>
                                <p class="mt-3">Find doctors by specialization and availability</p>
                            </div>
                        </div>
                        <div class="col-3">
                            <div class="text-center">
                                <div class="stat-card warning">
                                    <div class="stat-number">3</div>
                                    <div class="stat-label">Book</div>
                                </div>
                                <p class="mt-3">Schedule your appointment at a convenient time</p>
                            </div>
                        </div>
                        <div class="col-3">
                            <div class="text-center">
                                <div class="stat-card info">
                                    <div class="stat-number">4</div>
                                    <div class="stat-label">Visit</div>
                                </div>
                                <p class="mt-3">Attend your appointment and receive quality care</p>
                            </div>
                        </div>
                    </div>
                </div>
            </section>

            <!-- User Types Section -->
            <section class="mb-5">
                <div class="content-wrapper">
                    <h2 class="text-center mb-4">User Access</h2>
                    <div class="row">
                        <div class="col-4">
                            <div class="card">
                                <div class="card-header bg-primary text-white text-center">
                                    <i class="fas fa-user-injured fa-2x mb-2"></i>
                                    <h5>Patients</h5>
                                </div>
                                <div class="card-body">
                                    <ul class="list-unstyled">
                                        <li><i class="fas fa-check text-success"></i> Book appointments</li>
                                        <li><i class="fas fa-check text-success"></i> Search doctors</li>
                                        <li><i class="fas fa-check text-success"></i> View appointment history</li>
                                        <li><i class="fas fa-check text-success"></i> Manage profile</li>
                                    </ul>
                                    <a href="auth/register" class="btn btn-primary w-100">Register Now</a>
                                </div>
                            </div>
                        </div>
                        <div class="col-4">
                            <div class="card">
                                <div class="card-header bg-success text-white text-center">
                                    <i class="fas fa-user-md fa-2x mb-2"></i>
                                    <h5>Doctors</h5>
                                </div>
                                <div class="card-body">
                                    <ul class="list-unstyled">
                                        <li><i class="fas fa-check text-success"></i> Manage appointments</li>
                                        <li><i class="fas fa-check text-success"></i> Update availability</li>
                                        <li><i class="fas fa-check text-success"></i> Patient records</li>
                                        <li><i class="fas fa-check text-success"></i> Prescriptions</li>
                                    </ul>
                                    <a href="auth/login" class="btn btn-success w-100">Doctor Login</a>
                                </div>
                            </div>
                        </div>
                        <div class="col-4">
                            <div class="card">
                                <div class="card-header bg-danger text-white text-center">
                                    <i class="fas fa-user-shield fa-2x mb-2"></i>
                                    <h5>Administrators</h5>
                                </div>
                                <div class="card-body">
                                    <ul class="list-unstyled">
                                        <li><i class="fas fa-check text-success"></i> Manage doctors</li>
                                        <li><i class="fas fa-check text-success"></i> Monitor appointments</li>
                                        <li><i class="fas fa-check text-success"></i> Generate reports</li>
                                        <li><i class="fas fa-check text-success"></i> System management</li>
                                    </ul>
                                    <a href="auth/login" class="btn btn-danger w-100">Admin Login</a>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </section>
        </div>
    </main>

    <!-- Footer -->
    <footer class="bg-dark text-white text-center p-4 mt-5">
        <div class="container">
            <p>&copy; 2024 Hospital Appointment Booking System. All rights reserved.</p>
            <p>
                <a href="#" class="text-white">Privacy Policy</a> | 
                <a href="#" class="text-white">Terms of Service</a> | 
                <a href="#" class="text-white">Contact Us</a>
            </p>
        </div>
    </footer>

    <!-- Scripts -->
    <script src="js/main.js"></script>
</body>
</html>