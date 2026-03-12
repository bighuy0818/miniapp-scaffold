package com.miniapp.service;

import com.miniapp.entity.Order;
import java.util.List;
import java.util.Map;

public interface OrderService {
    Order create(Long userId, Map<String, Object> params);
    Order getById(Long id);
    List<Order> getList(Long userId, Integer status, Integer page, Integer size);
    void cancel(Long id, Long userId);
    void pay(Long id, Long userId);
    void confirmReceive(Long id, Long userId);
}
