package com.rasimin.sepatu.config;

public class DbConfig {
    // GANTI kalau port kamu bukan 3307
    public static final String HOST = "localhost";
    public static final int    PORT = 3306; // 3306 kalau default
    public static final String DB   = "penjualan_sepatu";

    // kredensial
    public static final String USER = "root";
    public static final String PASS = ""; // ganti sesuai password MySQL-mu

    // URL JDBC lengkap
    public static final String URL =
        "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB
        + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
}
