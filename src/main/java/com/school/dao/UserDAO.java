package com.school.dao;

import com.school.model.User;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for User entities.
 */
public interface UserDAO {
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
    Long save(User user);
    void updateLastLogin(Long id);
    void updatePassword(Long id, String passwordHash, String salt);
    void setActiveStatus(Long id, boolean active);
}
