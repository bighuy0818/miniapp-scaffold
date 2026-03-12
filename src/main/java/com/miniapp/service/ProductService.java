package com.miniapp.service;

import com.miniapp.entity.Product;
import java.util.List;

public interface ProductService {
    List<Product> getList(Long categoryId, Long brandId, String keyword, Integer page, Integer size);
    List<Product> getRecommendList();
    Product getById(Long id);
    void add(Product product);
    void update(Product product);
    void delete(Long id);
    void updateStock(Long id, Integer quantity);
}
