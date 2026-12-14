package com.school.util;

import com.school.model.Faculty;
import com.school.model.Role;
import com.school.model.Student;
import com.school.model.User;

/**
 * Singleton managing the active authenticated session.
 */
public final class SessionManager {

    private static SessionManager instance;

    private User currentUser;
    private Student currentStudent;
    private Faculty currentFaculty;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(User user, Student student, Faculty faculty) {
        this.currentUser = user;
        this.currentStudent = student;
        this.currentFaculty = faculty;
    }

    public void logout() {
        this.currentUser = null;
        this.currentStudent = null;
        this.currentFaculty = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public Student getCurrentStudent() {
        return currentStudent;
    }

    public Faculty getCurrentFaculty() {
        return currentFaculty;
    }

    public Role getCurrentRole() {
        return currentUser != null ? currentUser.getRole() : null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.getRole() == Role.ADMIN;
    }

    public boolean isTeacher() {
        return currentUser != null && currentUser.getRole() == Role.TEACHER;
    }

    public boolean isStudent() {
        return currentUser != null && currentUser.getRole() == Role.STUDENT;
    }

    public String getDisplayName() {
        if (currentUser == null) return "Guest";
        if (currentStudent != null) {
            return currentStudent.getName() + " (" + currentStudent.getRollNo() + ")";
        }
        if (currentFaculty != null) {
            return currentFaculty.getName() + " (" + currentFaculty.getEmpCode() + ")";
        }
        return currentUser.getUsername();
    }
}
