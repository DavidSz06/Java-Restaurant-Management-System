package com.restaurant.service;

import com.restaurant.exception.UnauthorizedActionException;
import com.restaurant.model.enums.Role;
import com.restaurant.model.user.Staff;
import com.restaurant.repository.Repository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Who is logged in, and whether they may do something. Every other service asks require(...)
 * before it changes anything, so a forbidden action is stopped here even if the UI showed the button.
 */
public class AuthService {

    private final Repository<Staff> staffRepo;
    private Staff currentUser;

    public AuthService(Repository<Staff> staffRepo) {
        this.staffRepo = staffRepo;
    }

    public Staff login(String username, String password) throws UnauthorizedActionException {
        for (Staff s : staffRepo.findAll()) {
            if (s.getUsername().equals(username) && s.isActive() && s.getPasswordHash().equals(hash(password))) {
                currentUser = s;
                return s;
            }
        }
        throw new UnauthorizedActionException("Wrong username or password");
    }

    public void logout() {
        currentUser = null;
    }

    public Staff getCurrentUser() {
        return currentUser;
    }

    /** Throws unless the logged-in user has one of the allowed roles. A MANAGER may do everything. */
    public void require(Role... allowed) throws UnauthorizedActionException {
        if (currentUser == null) {
            throw new UnauthorizedActionException("Please log in first");
        }
        Role role = currentUser.getRole();
        if (role == Role.MANAGER) {
            return;
        }
        for (Role r : allowed) {
            if (r == role) {
                return;
            }
        }
        throw new UnauthorizedActionException("A " + role + " is not allowed to do this");
    }

    /** SHA-256 of the text as 64 lowercase hex characters. Passwords are stored only like this. */
    public static String hash(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            String hex = "";
            for (byte b : bytes) {
                hex += String.format("%02x", b);
            }
            return hex;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is missing from this Java", e);
        }
    }
}
