package com.hospital.service;

import com.hospital.dao.UserDAO;
import com.hospital.model.User;
import com.hospital.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpSession;

public class AuthenticationService {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);
    private static final String SESSION_USER_KEY = "loggedInUser";
    
    private UserDAO userDAO;

    public AuthenticationService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Authenticate user with username/email and password
     */
    public User authenticate(String usernameOrEmail, String password) {
        if (usernameOrEmail == null || password == null || 
            usernameOrEmail.trim().isEmpty() || password.trim().isEmpty()) {
            logger.warn("Authentication attempt with empty credentials");
            return null;
        }

        User user = null;
        
        // Try to find user by username first, then by email
        if (usernameOrEmail.contains("@")) {
            user = userDAO.getUserByEmail(usernameOrEmail.trim());
        } else {
            user = userDAO.getUserByUsername(usernameOrEmail.trim());
        }

        if (user == null) {
            logger.warn("Authentication failed: User not found - {}", usernameOrEmail);
            return null;
        }

        if (!user.isActive()) {
            logger.warn("Authentication failed: User account is inactive - {}", usernameOrEmail);
            return null;
        }

        // Verify password
        if (PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            logger.info("Authentication successful for user: {}", user.getUsername());
            return user;
        } else {
            logger.warn("Authentication failed: Invalid password for user - {}", usernameOrEmail);
            return null;
        }
    }

    /**
     * Register a new user
     */
    public boolean registerUser(User user, String password) {
        try {
            // Validate input
            if (user == null || password == null || password.trim().isEmpty()) {
                logger.warn("Registration failed: Invalid input data");
                return false;
            }

            // Validate password strength
            String passwordValidationMessage = PasswordUtil.getPasswordValidationMessage(password);
            if (passwordValidationMessage != null) {
                logger.warn("Registration failed: {}", passwordValidationMessage);
                return false;
            }

            // Check if username already exists
            if (userDAO.isUsernameExists(user.getUsername(), 0)) {
                logger.warn("Registration failed: Username already exists - {}", user.getUsername());
                return false;
            }

            // Check if email already exists
            if (userDAO.isEmailExists(user.getEmail(), 0)) {
                logger.warn("Registration failed: Email already exists - {}", user.getEmail());
                return false;
            }

            // Hash password and create user
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            boolean created = userDAO.createUser(user);
            
            if (created) {
                logger.info("User registered successfully: {}", user.getUsername());
            }
            
            return created;
        } catch (Exception e) {
            logger.error("Error during user registration", e);
            return false;
        }
    }

    /**
     * Change user password
     */
    public boolean changePassword(int userId, String currentPassword, String newPassword) {
        try {
            User user = userDAO.getUserById(userId);
            if (user == null) {
                logger.warn("Password change failed: User not found - {}", userId);
                return false;
            }

            // Verify current password
            if (!PasswordUtil.verifyPassword(currentPassword, user.getPasswordHash())) {
                logger.warn("Password change failed: Invalid current password for user - {}", userId);
                return false;
            }

            // Validate new password
            String passwordValidationMessage = PasswordUtil.getPasswordValidationMessage(newPassword);
            if (passwordValidationMessage != null) {
                logger.warn("Password change failed: {}", passwordValidationMessage);
                return false;
            }

            // Update password
            String newPasswordHash = PasswordUtil.hashPassword(newPassword);
            boolean updated = userDAO.updateUserPassword(userId, newPasswordHash);
            
            if (updated) {
                logger.info("Password changed successfully for user: {}", userId);
            }
            
            return updated;
        } catch (Exception e) {
            logger.error("Error during password change for user: {}", userId, e);
            return false;
        }
    }

    /**
     * Create user session
     */
    public void createUserSession(HttpSession session, User user) {
        if (session != null && user != null) {
            session.setAttribute(SESSION_USER_KEY, user);
            session.setMaxInactiveInterval(30 * 60); // 30 minutes
            logger.info("Session created for user: {}", user.getUsername());
        }
    }

    /**
     * Get logged in user from session
     */
    public User getLoggedInUser(HttpSession session) {
        if (session != null) {
            return (User) session.getAttribute(SESSION_USER_KEY);
        }
        return null;
    }

    /**
     * Check if user is logged in
     */
    public boolean isUserLoggedIn(HttpSession session) {
        return getLoggedInUser(session) != null;
    }

    /**
     * Check if user has specific role
     */
    public boolean hasRole(HttpSession session, User.UserRole role) {
        User user = getLoggedInUser(session);
        return user != null && user.getRole() == role;
    }

    /**
     * Check if user is admin
     */
    public boolean isAdmin(HttpSession session) {
        return hasRole(session, User.UserRole.ADMIN);
    }

    /**
     * Check if user is doctor
     */
    public boolean isDoctor(HttpSession session) {
        return hasRole(session, User.UserRole.DOCTOR);
    }

    /**
     * Check if user is patient
     */
    public boolean isPatient(HttpSession session) {
        return hasRole(session, User.UserRole.PATIENT);
    }

    /**
     * Logout user
     */
    public void logout(HttpSession session) {
        if (session != null) {
            User user = getLoggedInUser(session);
            if (user != null) {
                logger.info("User logged out: {}", user.getUsername());
            }
            session.invalidate();
        }
    }

    /**
     * Validate user access to resource
     */
    public boolean validateAccess(HttpSession session, User.UserRole requiredRole) {
        User user = getLoggedInUser(session);
        if (user == null) {
            return false;
        }

        // Admin has access to everything
        if (user.getRole() == User.UserRole.ADMIN) {
            return true;
        }

        // Check specific role
        return user.getRole() == requiredRole;
    }
}