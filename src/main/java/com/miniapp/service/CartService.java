package com.miniapp.service;

import com.miniapp.entity.Cart;
import java.util.List;

public interface CartService {
    List<Cart> getList(Long userId);
    void add(Long userId, Long productId, Integer quantity);
    void updateQuantity(Long id, Long userId, Integer quantity);
    void delete(Long id, Long userId);
    void clear(Long userId);
}
