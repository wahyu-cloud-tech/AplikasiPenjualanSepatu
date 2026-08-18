package com.rasimin.sepatu.dao.impl;

import com.rasimin.sepatu.core.DB;
import com.rasimin.sepatu.dao.OrderDao;
import com.rasimin.sepatu.model.Order;
import com.rasimin.sepatu.model.OrderItem;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementasi OrderDao ke MySQL sesuai struktur tabel:
 *
 *   orders(
 *      id BIGINT PK,
 *      customer_name VARCHAR(120),
 *      email VARCHAR(120),
 *      alamat TEXT,
 *      tanggal DATE,
 *      total DOUBLE
 *   )
 *
 *   order_items(
 *      id BIGINT PK,
 *      order_id BIGINT FK -> orders(id),
 *      kode_produk VARCHAR(20) FK -> products(kode),
 *      qty INT,
 *      harga DOUBLE,
 *      subtotal DOUBLE
 *   )
 */
public class OrderDaoImpl implements OrderDao {

    @Override
    public Long insert(Order order, List<OrderItem> items) {
        String sqlOrder =
                "INSERT INTO orders (customer_name, email, alamat, tanggal, total) " +
                "VALUES (?,?,?,?,?)";

        String sqlItem =
                "INSERT INTO order_items (order_id, kode_produk, qty, harga, subtotal) " +
                "VALUES (?,?,?,?,?)";

        try (Connection c = DB.getConnection()) {
            c.setAutoCommit(false);

            // Hitung total dari detail
            double total = 0.0;
            for (OrderItem it : items) {
                double subtotal = it.getQty() * it.getHarga();
                it.setSubtotal(subtotal);
                total += subtotal;
            }
            order.setTotal(total);

            Long orderId;

            // Simpan header orders
            try (PreparedStatement ps =
                         c.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, order.getCustomerName());
                ps.setString(2, order.getEmail());
                ps.setString(3, order.getAlamat());

                LocalDate tgl = order.getTanggal();
                if (tgl == null) tgl = LocalDate.now();
                ps.setDate(4, Date.valueOf(tgl));

                ps.setDouble(5, order.getTotal());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        orderId = rs.getLong(1);
                    } else {
                        c.rollback();
                        throw new SQLException("Gagal mengambil ID order baru.");
                    }
                }
            }

            // Simpan detail order_items
            try (PreparedStatement psItem = c.prepareStatement(sqlItem)) {
                for (OrderItem it : items) {
                    psItem.setLong(1, orderId);
                    psItem.setString(2, it.getKodeProduk());
                    psItem.setInt(3, it.getQty());
                    psItem.setDouble(4, it.getHarga());
                    psItem.setDouble(5, it.getSubtotal());
                    psItem.addBatch();
                }
                psItem.executeBatch();
            }

            c.commit();
            return orderId;

        } catch (SQLException e) {
            throw new RuntimeException("Gagal insert order", e);
        }
    }

    @Override
    public List<Order> findAll() {
        String sql = """
                SELECT
                    o.id            AS order_id,
                    o.customer_name AS customer_name,
                    o.email         AS email,
                    o.alamat        AS alamat,
                    o.tanggal       AS tanggal,
                    o.total         AS order_total,
                    i.id            AS item_id,
                    i.kode_produk   AS kode_produk,
                    i.qty           AS qty,
                    i.harga         AS harga,
                    i.subtotal      AS subtotal
                FROM orders o
                LEFT JOIN order_items i ON i.order_id = o.id
                ORDER BY o.tanggal, o.id, i.id
                """;

        Map<Long, Order> map = new LinkedHashMap<>();

        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                long orderId = rs.getLong("order_id");

                // Ambil / buat objek Order
                Order o = map.get(orderId);
                if (o == null) {
                    o = new Order();
                    o.setId(orderId);
                    o.setCustomerName(rs.getString("customer_name"));
                    o.setEmail(rs.getString("email"));
                    o.setAlamat(rs.getString("alamat"));

                    Date tgl = rs.getDate("tanggal");
                    if (tgl != null) {
                        o.setTanggal(tgl.toLocalDate());
                    }

                    o.setTotal(rs.getDouble("order_total"));
                    o.setItems(new ArrayList<>());
                    map.put(orderId, o);
                }

                // Kalau item_id tidak null, tambahkan detail
                long itemId = rs.getLong("item_id");
                if (!rs.wasNull()) {
                    OrderItem it = new OrderItem();
                    it.setId(itemId);
                    it.setOrderId(orderId);
                    it.setKodeProduk(rs.getString("kode_produk"));
                    it.setQty(rs.getInt("qty"));
                    it.setHarga(rs.getDouble("harga"));
                    it.setSubtotal(rs.getDouble("subtotal"));
                    o.getItems().add(it);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Gagal load data order", e);
        }

        return new ArrayList<>(map.values());
    }

    @Override
    public void deleteById(Long id) {
        String deleteItems = "DELETE FROM order_items WHERE order_id = ?";
        String deleteOrder = "DELETE FROM orders WHERE id = ?";

        try (Connection c = DB.getConnection()) {
            c.setAutoCommit(false);

            try (PreparedStatement ps1 = c.prepareStatement(deleteItems)) {
                ps1.setLong(1, id);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = c.prepareStatement(deleteOrder)) {
                ps2.setLong(1, id);
                ps2.executeUpdate();
            }

            c.commit();

        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus order id=" + id, e);
        }
    }
}
