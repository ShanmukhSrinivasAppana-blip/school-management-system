package com.school.service;

import com.school.dao.FacultyDAO;
import com.school.dao.FacultyDAOImpl;
import com.school.dao.StudentDAO;
import com.school.dao.StudentDAOImpl;
import com.school.dao.UserDAO;
import com.school.dao.UserDAOImpl;
import com.school.exception.AuthException;
import com.school.model.Faculty;
import com.school.model.Role;
import com.school.model.Student;
import com.school.model.User;
import com.school.util.PasswordUtil;
import com.school.util.SessionManager;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Service managing user authentication, role verification, and failed attempt lockouts.
 */
public class AuthService {
    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());
    public static final int MAX_FAILED_ATTEMPTS = 5;

    private final UserDAO userDAO;
    private final StudentDAO studentDAO;
    private final FacultyDAO facultyDAO;

    // In-memory tracking for failed attempts per username
    private static final Map<String, Integer> FAILED_ATTEMPTS = new ConcurrentHashMap<>();
    private static final Map<String, Long> LOCKOUT_TIMESTAMP = new ConcurrentHashMap<>();
    private static final long LOCKOUT_DURATION_MS = 60 * 1000; // 1 minute lockout

    public AuthService() {
        this(new UserDAOImpl(), new StudentDAOImpl(), new FacultyDAOImpl());
    }

    public AuthService(UserDAO userDAO, StudentDAO studentDAO, FacultyDAO facultyDAO) {
        this.userDAO = userDAO;
        this.studentDAO = studentDAO;
        this.facultyDAO = facultyDAO;
    }

    /**
     * Authenticates a user with username and password.
     *
     * @param username username string
     * @param password password character array
     * @return authenticated User entity
     * @throws AuthException if invalid credentials or account locked
     */
    public User authenticate(String username, char[] password) {
        if (username == null || username.trim().isEmpty()) {
            throw new AuthException("Username cannot be empty.");
        }
        if (password == null || password.length == 0) {
            throw new AuthException("Password cannot be empty.");
        }

        String userKey = username.trim().toLowerCase();

        // Check lockout
        if (isLockedOut(userKey)) {
            long remainingSec = getRemainingLockoutSeconds(userKey);
            throw new AuthException("Account temporarily locked due to 5 consecutive failed attempts. Please retry in " + remainingSec + " seconds.");
        }

        Optional<User> userOpt = userDAO.findByUsername(username.trim());
        if (userOpt.isEmpty()) {
            recordFailedAttempt(userKey);
            throw new AuthException("Invalid username or password.");
        }

        User user = userOpt.get();
        if (!user.isActive()) {
            throw new AuthException("This account has been deactivated. Please contact an administrator.");
        }

        boolean passwordValid = PasswordUtil.verifyPassword(password, user.getSalt(), user.getPasswordHash());
        if (!passwordValid) {
            recordFailedAttempt(userKey);
            int attempts = FAILED_ATTEMPTS.getOrDefault(userKey, 0);
            int remaining = MAX_FAILED_ATTEMPTS - attempts;
            if (remaining > 0) {
                throw new AuthException("Invalid username or password. (" + remaining + " attempts remaining before lockout)");
            } else {
                throw new AuthException("Account locked after 5 failed attempts. Please wait 60 seconds before retrying.");
            }
        }

        // Reset failed attempts on success
        FAILED_ATTEMPTS.remove(userKey);
        LOCKOUT_TIMESTAMP.remove(userKey);

        // Fetch linked entity
        Student student = null;
        Faculty faculty = null;
        if (user.getRole() == Role.STUDENT && user.getLinkedId() != null) {
            student = studentDAO.findById(user.getLinkedId()).orElse(null);
        } else if (user.getRole() == Role.TEACHER && user.getLinkedId() != null) {
            faculty = facultyDAO.findById(user.getLinkedId()).orElse(null);
        }

        // Establish session
        SessionManager.getInstance().login(user, student, faculty);

        // Update last login timestamp in background
        try {
            userDAO.updateLastLogin(user.getId());
        } catch (Exception ex) {
            LOGGER.warning("Could not update last login timestamp: " + ex.getMessage());
        }

        LOGGER.info("User logged in successfully: " + user.getUsername() + " (" + user.getRole() + ")");
        return user;
    }

    private void recordFailedAttempt(String userKey) {
        int current = FAILED_ATTEMPTS.getOrDefault(userKey, 0) + 1;
        FAILED_ATTEMPTS.put(userKey, current);
        if (current >= MAX_FAILED_ATTEMPTS) {
            LOCKOUT_TIMESTAMP.put(userKey, System.currentTimeMillis());
            LOGGER.warning("User " + userKey + " has been locked out after 5 failed attempts.");
        }
    }

    public boolean isLockedOut(String userKey) {
        Long lockTime = LOCKOUT_TIMESTAMP.get(userKey.toLowerCase());
        if (lockTime == null) {
            return false;
        }
        if (System.currentTimeMillis() - lockTime > LOCKOUT_DURATION_MS) {
            // Lockout expired
            LOCKOUT_TIMESTAMP.remove(userKey.toLowerCase());
            FAILED_ATTEMPTS.remove(userKey.toLowerCase());
            return false;
        }
        return true;
    }

    public long getRemainingLockoutSeconds(String userKey) {
        Long lockTime = LOCKOUT_TIMESTAMP.get(userKey.toLowerCase());
        if (lockTime == null) return 0;
        long elapsed = System.currentTimeMillis() - lockTime;
        return Math.max(0, (LOCKOUT_DURATION_MS - elapsed) / 1000);
    }

    public void resetFailedAttempts(String userKey) {
        FAILED_ATTEMPTS.remove(userKey.toLowerCase());
        LOCKOUT_TIMESTAMP.remove(userKey.toLowerCase());
    }
}
