package com.rasimin.sepatu.dao.impl;

import com.rasimin.sepatu.core.DB;
import com.rasimin.sepatu.dao.ProductDao;
import com.rasimin.sepatu.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDaoImpl implements ProductDao {

    private Product map(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setKode(rs.getString("kode"));
        p.setNama(rs.getString("nama"));
        p.setKategori(rs.getString("kategori"));
        p.setMerek(rs.getString("merek"));
        p.setWarna(rs.getString("warna"));
        p.setUkuran(rs.getInt("ukuran"));
        p.setHarga(rs.getDouble("harga"));
        p.setStok(rs.getInt("stok"));
        return p;
    }

    @Override
    public Product findByKode(String kode) {
        String sql = "SELECT * FROM products WHERE kode=?";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<Product> search(String q) {
        List<Product> list = new ArrayList<>();
        String sql = """
            SELECT * FROM products
            WHERE nama LIKE ? OR kategori LIKE ? OR merek LIKE ?
            ORDER BY nama
            """;
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String s = "%" + (q == null ? "" : q) + "%";
            ps.setString(1, s);
            ps.setString(2, s);
            ps.setString(3, s);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // ===== METHOD TAMBAHAN UNTUK COMBOBOX PESANAN =====
    @Override
    public List<Product> getAll() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY nama";

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(map(rs));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    // =================================================

    @Override
    public void insert(Product p) {
        String sql = "INSERT INTO products(kode,nama,kategori,merek,warna,ukuran,harga,stok) VALUES(?,?,?,?,?,?,?,?)";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getKategori());
            ps.setString(4, p.getMerek());
            ps.setString(5, p.getWarna());
            ps.setInt(6, p.getUkuran());
            ps.setDouble(7, p.getHarga());
            ps.setInt(8, p.getStok());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(Product p) {
        String sql = "UPDATE products SET nama=?, kategori=?, merek=?, warna=?, ukuran=?, harga=?, stok=? WHERE kode=?";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getKategori());
            ps.setString(3, p.getMerek());
            ps.setString(4, p.getWarna());
            ps.setInt(5, p.getUkuran());
            ps.setDouble(6, p.getHarga());
            ps.setInt(7, p.getStok());
            ps.setString(8, p.getKode());
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String kode) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE kode=?")) {
            ps.setString(1, kode);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
