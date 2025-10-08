<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register - Hospital Booking System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</head>
<body class="bg-light">
    <div class="container">
        <div class="row justify-content-center" style="min-height: 100vh; align-items: center; padding: 2rem 0;">
            <div class="col-6">
                <div class="card">
                    <div class="card-header text-center bg-success text-white">
                        <h4><i class="fas fa-user-plus"></i> Patient Registration</h4>
                        <p class="mb-0">Create your account to book appointments</p>
                    </div>
                    <div class="card-body">
                        <!-- Alert Messages -->
                        <c:if test="${not empty error}">
                            <div class="alert alert-danger">
                                <i class="fas fa-exclamation-circle"></i> ${error}
                            </div>
                        </c:if>
                        
                        <c:if test="${not empty success}">
                            <div class="alert alert-success">
                                <i class="fas fa-check-circle"></i> ${success}
                            </div>
                        </c:if>

                        <!-- Registration Form -->
                        <form action="${pageContext.request.contextPath}/auth/register" method="post" data-ajax="true">
                            <div class="row">
                                <!-- Account Information -->
                                <div class="col-6">
                                    <h6 class="text-primary mb-3">
                                        <i class="fas fa-user-circle"></i> Account Information
                                    </h6>
                                    
                                    <div class="form-group">
                                        <label for="username" class="form-label">Username *</label>
                                        <input type="text" 
                                               class="form-control" 
                                               id="username" 
                                               name="username" 
                                               required 
                                               placeholder="Choose a username">
                                        <div class="form-text">Must be unique and at least 3 characters</div>
                                    </div>

                                    <div class="form-group">
                                        <label for="email" class="form-label">Email Address *</label>
                                        <input type="email" 
                                               class="form-control" 
                                               id="email" 
                                               name="email" 
                                               required 
                                               placeholder="your.email@example.com">
                                    </div>

                                    <div class="form-group">
                                        <label for="password" class="form-label">Password *</label>
                                        <input type="password" 
                                               class="form-control" 
                                               id="password" 
                                               name="password" 
                                               required 
                                               placeholder="Create a strong password">
                                        <div class="form-text">
                                            Must contain uppercase, lowercase, number, and special character
                                        </div>
                                    </div>

                                    <div class="form-group">
                                        <label for="confirmPassword" class="form-label">Confirm Password *</label>
                                        <input type="password" 
                                               class="form-control" 
                                               id="confirmPassword" 
                                               name="confirmPassword" 
                                               required 
                                               placeholder="Confirm your password">
                                    </div>
                                </div>

                                <!-- Personal Information -->
                                <div class="col-6">
                                    <h6 class="text-info mb-3">
                                        <i class="fas fa-id-card"></i> Personal Information
                                    </h6>
                                    
                                    <div class="form-group">
                                        <label for="firstName" class="form-label">First Name *</label>
                                        <input type="text" 
                                               class="form-control" 
                                               id="firstName" 
                                               name="firstName" 
                                               required 
                                               placeholder="Your first name">
                                    </div>

                                    <div class="form-group">
                                        <label for="lastName" class="form-label">Last Name *</label>
                                        <input type="text" 
                                               class="form-control" 
                                               id="lastName" 
                                               name="lastName" 
                                               required 
                                               placeholder="Your last name">
                                    </div>

                                    <div class="form-group">
                                        <label for="phone" class="form-label">Phone Number</label>
                                        <input type="tel" 
                                               class="form-control" 
                                               id="phone" 
                                               name="phone" 
                                               placeholder="Your phone number">
                                    </div>

                                    <div class="form-group">
                                        <label for="dateOfBirth" class="form-label">Date of Birth</label>
                                        <input type="date" 
                                               class="form-control" 
                                               id="dateOfBirth" 
                                               name="dateOfBirth">
                                    </div>

                                    <div class="form-group">
                                        <label for="gender" class="form-label">Gender</label>
                                        <select class="form-control form-select" id="gender" name="gender">
                                            <option value="">Select Gender</option>
                                            <option value="MALE">Male</option>
                                            <option value="FEMALE">Female</option>
                                            <option value="OTHER">Other</option>
                                        </select>
                                    </div>
                                </div>
                            </div>

                            <!-- Address -->
                            <div class="form-group">
                                <label for="address" class="form-label">
                                    <i class="fas fa-map-marker-alt"></i> Address
                                </label>
                                <textarea class="form-control" 
                                          id="address" 
                                          name="address" 
                                          rows="2" 
                                          placeholder="Your complete address"></textarea>
                            </div>

                            <!-- Terms and Conditions -->
                            <div class="form-group">
                                <div class="d-flex align-items-center">
                                    <input type="checkbox" id="agreeTerms" name="agreeTerms" required>
                                    <label for="agreeTerms" class="form-label ml-2">
                                        I agree to the <a href="#" class="text-primary">Terms and Conditions</a> 
                                        and <a href="#" class="text-primary">Privacy Policy</a> *
                                    </label>
                                </div>
                            </div>

                            <!-- Submit Button -->
                            <button type="submit" class="btn btn-success w-100 mb-3">
                                <i class="fas fa-user-plus"></i> Create Account
                            </button>
                        </form>

                        <!-- Divider -->
                        <div class="text-center mb-3">
                            <span class="text-muted">or</span>
                        </div>

                        <!-- Login Link -->
                        <div class="text-center">
                            <p class="mb-0">Already have an account?</p>
                            <a href="${pageContext.request.contextPath}/auth/login" class="btn btn-outline-primary w-100">
                                <i class="fas fa-sign-in-alt"></i> Sign In
                            </a>
                        </div>
                    </div>
                    <div class="card-footer text-center text-muted">
                        <small>
                            <i class="fas fa-shield-alt"></i> 
                            Your personal information is secure and will not be shared
                        </small>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- Back to Home -->
    <div style="position: fixed; top: 20px; left: 20px;">
        <a href="${pageContext.request.contextPath}/" class="btn btn-outline-secondary">
            <i class="fas fa-arrow-left"></i> Back to Home
        </a>
    </div>

    <!-- Scripts -->
    <script src="${pageContext.request.contextPath}/js/main.js"></script>
    <script>
        // Password confirmation validation
        document.getElementById('confirmPassword').addEventListener('input', function() {
            const password = document.getElementById('password').value;
            const confirmPassword = this.value;
            
            if (password !== confirmPassword) {
                this.classList.add('is-invalid');
                this.classList.remove('is-valid');
            } else {
                this.classList.remove('is-invalid');
                this.classList.add('is-valid');
            }
        });

        // Password strength indicator
        document.getElementById('password').addEventListener('input', function() {
            const password = this.value;
            const hasUpper = /[A-Z]/.test(password);
            const hasLower = /[a-z]/.test(password);
            const hasNumber = /\d/.test(password);
            const hasSpecial = /[!@#$%^&*(),.?":{}|<>]/.test(password);
            const isLongEnough = password.length >= 8;
            
            if (hasUpper && hasLower && hasNumber && hasSpecial && isLongEnough) {
                this.classList.remove('is-invalid');
                this.classList.add('is-valid');
            } else {
                this.classList.add('is-invalid');
                this.classList.remove('is-valid');
            }
        });
    </script>
</body>
</html>