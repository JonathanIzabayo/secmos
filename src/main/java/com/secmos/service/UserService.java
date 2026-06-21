package com.secmos.service;

import com.secmos.dto.UserRegistrationDto;
import com.secmos.entity.User;
import com.secmos.repository.UserRepository;
import com.secmos.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public User registerUser(UserRegistrationDto registrationDto) {
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();  // FIXED: Removed builder pattern
        user.setFullName(registrationDto.getFullName());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        user.setRole("USER");  // FIXED: Role as String
        user.setActive(true);

        return userRepository.save(user);
    }

    // NEW: Find by email (returns null if not found - for admin create user check)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    // NEW: Find by email with exception (for login)
    public User findByEmailOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    public User findById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getAllActiveUsers() {
        return userRepository.findAll().stream()
                .filter(User::isEnabled)
                .collect(Collectors.toList());
    }

    // NEW: Save user (for admin creation)
    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }

    // NEW: Update user (for admin edit)
    @Transactional
    public User update(User user) {
        return userRepository.save(user);
    }

    // NEW: Delete user permanently
    @Transactional
    public void deleteUser(Long userId) {
        User user = findById(userId);
        userRepository.delete(user);
    }

    @Transactional
    public void deactivateUser(Long userId) {
        User user = findById(userId);
        user.setActive(false);
        userRepository.save(user);
    }

    @Transactional
    public void activateUser(Long userId) {
        User user = findById(userId);
        user.setActive(true);
        userRepository.save(user);
    }

    @Transactional
    public void updateUserRole(Long userId, String role) {
        User user = findById(userId);
        user.setRole(role);
        userRepository.save(user);
    }

    @Transactional
    public void changePassword(Long userId, String newPassword) {
        User user = findById(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public long getTotalUserCount() {
        return userRepository.count();
    }
}