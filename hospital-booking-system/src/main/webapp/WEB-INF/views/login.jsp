<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Hospital Booking System</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/main.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
</head>
<body class="bg-light">
    <div class="container">
        <div class="row justify-content-center" style="min-height: 100vh; align-items: center;">
            <div class="col-4">
                <div class="card">
                    <div class="card-header text-center bg-primary text-white">
                        <h4><i class="fas fa-hospital"></i> Hospital Booking System</h4>
                        <p class="mb-0">Please sign in to your account</p>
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

                        <!-- Login Form -->
                        <form action="${pageContext.request.contextPath}/auth/login" method="post" data-ajax="true">
                            <div class="form-group">
                                <label for="usernameOrEmail" class="form-label">
                                    <i class="fas fa-user"></i> Username or Email
                                </label>
                                <input type="text" 
                                       class="form-control" 
                                       id="usernameOrEmail" 
                                       name="usernameOrEmail" 
                                       required 
                                       placeholder="Enter your username or email">
                            </div>

                            <div class="form-group">
                                <label for="password" class="form-label">
                                    <i class="fas fa-lock"></i> Password
                                </label>
                                <input type="password" 
                                       class="form-control" 
                                       id="password" 
                                       name="password" 
                                       required 
                                       placeholder="Enter your password">
                            </div>

                            <div class="form-group">
                                <div class="d-flex justify-content-between align-items-center">
                                    <div>
                                        <input type="checkbox" id="rememberMe" name="rememberMe">
                                        <label for="rememberMe" class="form-label">Remember me</label>
                                    </div>
                                    <a href="#" class="text-primary">Forgot password?</a>
                                </div>
                            </div>

                            <button type="submit" class="btn btn-primary w-100 mb-3">
                                <i class="fas fa-sign-in-alt"></i> Sign In
                            </button>
                        </form>

                        <!-- Divider -->
                        <div class="text-center mb-3">
                            <span class="text-muted">or</span>
                        </div>

                        <!-- Register Link -->
                        <div class="text-center">
                            <p class="mb-0">Don't have an account?</p>
                            <a href="${pageContext.request.contextPath}/auth/register" class="btn btn-outline-primary w-100">
                                <i class="fas fa-user-plus"></i> Create Account
                            </a>
                        </div>
                    </div>
                    <div class="card-footer text-center text-muted">
                        <small>
                            <i class="fas fa-shield-alt"></i> 
                            Your data is secure and protected
                        </small>
                    </div>
                </div>

                <!-- Demo Accounts Info -->
                <div class="card mt-3">
                    <div class="card-header">
                        <h6><i class="fas fa-info-circle"></i> Demo Accounts</h6>
                    </div>
                    <div class="card-body">
                        <div class="row">
                            <div class="col-4">
                                <strong>Admin:</strong><br>
                                <small>admin / admin123</small>
                            </div>
                            <div class="col-4">
                                <strong>Doctor:</strong><br>
                                <small>doctor / doctor123</small>
                            </div>
                            <div class="col-4">
                                <strong>Patient:</strong><br>
                                <small>patient / patient123</small>
                            </div>
                        </div>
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
</body>
</html>