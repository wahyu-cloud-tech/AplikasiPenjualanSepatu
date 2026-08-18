package com.rasimin.sepatu.dao;

import com.rasimin.sepatu.model.Product;
import java.util.List;

public interface ProductDao {
    
    Product findByKode(String kode);
    List<Product> search(String q);
    
    List<Product> getAll();
    
    void insert(Product p);
    void update(Product p);
    void delete(String kode);
}
