package com.rasimin.sepatu.service;

import com.rasimin.sepatu.core.DB;
import com.rasimin.sepatu.model.User;
import com.rasimin.sepatu.ui.PasswordUi;
import com.rasimin.sepatu.ui.SessionUi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthService {

    private User map(ResultSet rs) throws Exception {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(rs.getString("role"));
        return u;
    }

    private User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email=?";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public User login(String email, String password){
        User u = findByEmail(email);
        if (u == null) return null;
        if (PasswordUi.matches(password, u.getPasswordHash())) {
            SessionUi.set(u);
            return u;
        }
        return null;
    }

    public boolean register(String name, String email, String password){
        if (findByEmail(email) != null) return false; // sudah terdaftar

        String sql = "INSERT INTO users(name,email,password_hash,role) VALUES(?,?,?,?)";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, PasswordUi.sha256(password));
            ps.setString(4, "USER");
            ps.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    public boolean resetPassword(String email, String newPassword){
        User u = findByEmail(email);
        if (u == null) return false;

        String sql = "UPDATE users SET password_hash=? WHERE id=?";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, PasswordUi.sha256(newPassword));
            ps.setInt(2, u.getId());
            ps.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
}
