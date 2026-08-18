package com.rasimin.sepatu.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Model order sesuai tabel:
 *
 *  orders(
 *      id BIGINT,
 *      customer_name VARCHAR(120),
 *      email VARCHAR(120),
 *      alamat TEXT,
 *      tanggal DATE,
 *      total DOUBLE
 *  )
 *
 *  + list OrderItem untuk detail.
 */
public class Order {

    private Long id;
    private String customerName;
    private String email;
    private String alamat;
    private LocalDate tanggal;
    private Double total;                // <--- yang dibutuhkan OrderDaoImpl
    private List<OrderItem> items = new ArrayList<>();

    public Order() {
    }

    // --- Getter & Setter utama ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public List<OrderItem> getItems() {
        if (items == null) {
            items = new ArrayList<>();
        }
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    // --- Utility kecil, opsional ---

    /** Hitung ulang total dari detail (qty * harga). */
    public void recalcTotalFromItems() {
        double sum = 0.0;
        if (items != null) {
            for (OrderItem it : items) {
                if (it != null) {
                    double subtotal = it.getQty() * it.getHarga();
                    it.setSubtotal(subtotal);
                    sum += subtotal;
                }
            }
        }
        this.total = sum;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", customerName='" + customerName + '\'' +
                ", email='" + email + '\'' +
                ", tanggal=" + tanggal +
                ", total=" + total +
                '}';
    }
}
