package com.rasimin.sepatu.service;

import com.rasimin.sepatu.dao.OrderDao;
import com.rasimin.sepatu.dao.impl.OrderDaoImpl;
import com.rasimin.sepatu.model.Order;
import com.rasimin.sepatu.model.OrderItem;

import java.util.List;

public class OrderService {

    private final OrderDao dao = new OrderDaoImpl();

    // ==========================================================
    //  SIMPAN ORDER + ITEM ITEM
    // ==========================================================
    public Long placeOrder(Order order, List<OrderItem> items) {
        if (order == null || items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Order atau item tidak boleh kosong");
        }
        return dao.insert(order, items);
    }

    // ==========================================================
    //  AMBIL SEMUA ORDER DARI DATABASE
    // ==========================================================
    public List<Order> getAll() {
        return dao.findAll();
    }

    // ==========================================================
    //  HAPUS ORDER BERDASARKAN ID (beserta item-itemnya)
    // ==========================================================
    public void deleteById(Long id) {
        if (id == null) {
            System.err.println("deleteById gagal: id NULL");
            return;
        }
        dao.deleteById(id);
    }

    // ==========================================================
    //  AMBIL ORDER BERDASARKAN ID (opsional, jika diperlukan)
    // ==========================================================
    public Order getById(Long id) {
        List<Order> list = dao.findAll();
        for (Order o : list) {
            if (o.getId().equals(id)) return o;
        }
        return null;
    }
}
