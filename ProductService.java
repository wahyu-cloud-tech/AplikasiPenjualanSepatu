package com.rasimin.sepatu.service;

import com.rasimin.sepatu.dao.ProductDao;
import com.rasimin.sepatu.dao.impl.ProductDaoImpl;
import com.rasimin.sepatu.model.Product;
import java.util.List;

public class ProductService {
    private final ProductDao dao = new ProductDaoImpl();

    public List<Product> search(String q){ return dao.search(q == null ? "" : q); }
    public Product findByKode(String kode){ return dao.findByKode(kode); }

    public void save(Product p){
        if (p == null) return;
        var existing = dao.findByKode(p.getKode());
        if (existing == null) dao.insert(p);
        else dao.update(p);
    }
    public void save(Product p, boolean isNew){ if(isNew) dao.insert(p); else dao.update(p); }
    public void delete(String kode){ dao.delete(kode); }
}
