package com.rasimin.sepatu;

import com.rasimin.sepatu.config.DbConfig;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;

public class TestKoneksi {
    public static void main(String[] args) {
        System.out.println("Mencoba koneksi ke: " + DbConfig.URL);
        try (Connection conn = DriverManager.getConnection(DbConfig.URL, DbConfig.USER, DbConfig.PASS)) {
            System.out.println("✅ Koneksi BERHASIL!");

            // Info server & versi driver
            DatabaseMetaData md = conn.getMetaData();
            System.out.println("Server  : " + md.getDatabaseProductName() + " " + md.getDatabaseProductVersion());
            System.out.println("Driver  : " + md.getDriverName() + " " + md.getDriverVersion());

            // Cek daftar tabel di database
            System.out.println("\nTabel di database '" + DbConfig.DB + "':");
            try (ResultSet rs = md.getTables(null, null, "%", new String[]{"TABLE"})) {
                int n = 0;
                while (rs.next()) {
                    System.out.println(" - " + rs.getString("TABLE_NAME"));
                    n++;
                }
                if (n == 0) System.out.println("(belum ada tabel — jalankan schema.sql dulu)");
            }
        } catch (Exception e) {
            System.out.println("❌ Gagal koneksi: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
