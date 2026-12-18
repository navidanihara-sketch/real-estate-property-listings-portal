package com.example.real_estate_property_listings_portal.user.service;
import com.example.real_estate_property_listings_portal.user.model.User;
import com.example.real_estate_property_listings_portal.user.repository.UserRepository;
import com.example.real_estate_property_listings_portal.user.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;
@Service
public class UserService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final CurrentUser currentUser;
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    public UserService(UserRepository repository, PasswordEncoder encoder, CurrentUser currentUser) {
        this.repository = repository; this.encoder = encoder; this.currentUser = currentUser;
    }
    private String required(String value, String label, int max) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(label + " is required.");
        String text = value.trim();
        if (text.length() > max) throw new IllegalArgumentException(label + " must be " + max + " characters or fewer.");
        return text;
    }
    private String email(String value) {
        String normalized = required(value, "Email", 254).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(normalized).matches()) throw new IllegalArgumentException("Enter a valid email address.");
        return normalized;
    }
    private String phone(String value) {
        if (value == null || value.isBlank()) return null;
        if (value.trim().length() > 30) throw new IllegalArgumentException("Phone must be 30 characters or fewer.");
        return value.trim();
    }
    private void validatePassword(String value) {
        if (value == null || value.isBlank() || value.length() < 8)
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        if (value.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Password must be at most 72 UTF-8 bytes (some characters use multiple bytes).");
    }
    @Transactional public User registerUser(String name, String email, String phone, String password, String confirmation) {
        String validName = required(name, "Name", 120);
        String validEmail = email(email);
        String validPhone = phone(phone);
        validatePassword(password);
        if (!password.equals(confirmation)) throw new IllegalArgumentException("Passwords do not match.");
        if (repository.existsByEmail(validEmail)) throw new IllegalArgumentException("Email is already registered.");
        User user = new User();
        user.setName(validName); user.setEmail(validEmail); user.setPhone(validPhone);
        user.setPasswordHash(encoder.encode(password));
        user.setRole("MEMBER"); user.setActive(true);
        return repository.saveAndFlush(user);
    }
    @Transactional(readOnly = true) public User getMyProfile() { return currentUser.requireUser(); }
    @Transactional public User updateMyProfile(String name, String email, String phone) {
        User user = currentUser.requireUser();
        String validName = required(name, "Name", 120);
        String validEmail = email(email);
        String validPhone = phone(phone);
        repository.findByEmail(validEmail).filter(u -> !u.getUserId().equals(user.getUserId()))
            .ifPresent(u -> { throw new IllegalArgumentException("Email is already in use."); });
        user.setName(validName); user.setEmail(validEmail); user.setPhone(validPhone);
        return repository.saveAndFlush(user);
    }
    @Transactional public void changeMyPassword(String currentPassword, String newPassword, String confirmation) {
        User user = currentUser.requireUser();
        if (currentPassword == null || !encoder.matches(currentPassword, user.getPasswordHash()))
            throw new IllegalArgumentException("Current password is incorrect.");
        validatePassword(newPassword);
        if (!newPassword.equals(confirmation)) throw new IllegalArgumentException("New passwords do not match.");
        if (encoder.matches(newPassword, user.getPasswordHash()))
            throw new IllegalArgumentException("Choose a different new password.");
        user.setPasswordHash(encoder.encode(newPassword));
        repository.saveAndFlush(user);
    }
    @Transactional(readOnly = true) public List<User> getAllUsers() {
        currentUser.requireAdmin();
        return repository.findAll(org.springframework.data.domain.Sort.by("userId"));
    }
    @Transactional public void setUserActive(Long userId, boolean active) {
        User admin = currentUser.requireAdmin();
        if (userId == null || userId <= 0) throw new IllegalArgumentException("Invalid user ID.");
        if (userId.equals(admin.getUserId())) throw new IllegalArgumentException("You cannot change your own account status here.");
        User target = repository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found."));
        // Keep administrator recovery outside this member-management screen.
        if ("ADMIN".equals(target.getRole())) throw new IllegalArgumentException("Administrator accounts cannot be deactivated here.");
        target.setActive(active); repository.saveAndFlush(target);
    }
}
