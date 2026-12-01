package com.foodpos.admin;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** A staff account. Passwords are stored as SHA-256 hashes, never as plain text. */
public class AdminModel implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_CASHIER = "CASHIER";

    private int adminId;
    private String username;
    private String passwordHash;
    private String role;

    public AdminModel(int adminId, String username, String password, String role) {
        this.adminId = adminId;
        this.username = username;
        this.passwordHash = hash(password);
        this.role = role;
    }

    public int getAdminId() {
        return adminId;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    public boolean checkPassword(String password) {
        return passwordHash.equals(hash(password));
    }

    public void setPassword(String newPassword) {
        this.passwordHash = hash(newPassword);
    }

    private static String hash(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
