package com.rasimin.sepatu.ui;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class PasswordUi {
    public static String sha256(String plain) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plain.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    public static boolean matches(String plain, String hash) {
        return sha256(plain).equalsIgnoreCase(hash);
    }
}
