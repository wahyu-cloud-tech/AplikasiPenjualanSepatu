package com.rasimin.sepatu.core;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Helper koneksi MySQL ke database penjualan_sepatu.
 */
public class DB {

    // --- SESUAIKAN DENGAN SETTING MYSQL MAS ---
    private static final String URL  =
    "jdbc:mysql://localhost:3306/penjualan_sepatu?serverTimezone=Asia/Jakarta";
private static final String USER = "root";
private static final String PASS = "";

 

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Driver MySQL tidak ditemukan", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
