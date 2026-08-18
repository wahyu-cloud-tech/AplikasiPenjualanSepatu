package com.rasimin.sepatu.dao;

import com.rasimin.sepatu.model.Order;
import com.rasimin.sepatu.model.OrderItem;

import java.util.List;

public interface OrderDao {

    /** Simpan 1 order + list item, mengembalikan ID order baru */
    Long insert(Order order, List<OrderItem> items);

    /** Ambil semua order + item (untuk laporan) */
    List<Order> findAll();

    /** Hapus order berdasarkan ID (beserta item-nya) */
    void deleteById(Long id);
}
