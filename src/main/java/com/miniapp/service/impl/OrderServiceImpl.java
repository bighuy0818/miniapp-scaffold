package com.miniapp.service.impl;

import com.miniapp.common.BusinessException;
import com.miniapp.entity.*;
import com.miniapp.mapper.*;
import com.miniapp.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final UserAddressMapper addressMapper;

    public OrderServiceImpl(OrderMapper orderMapper, OrderItemMapper orderItemMapper,
                          CartMapper cartMapper, ProductMapper productMapper,
                          UserAddressMapper addressMapper) {
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
        this.addressMapper = addressMapper;
    }

    @Override
    @Transactional
    public Order create(Long userId, Map<String, Object> params) {
        Long addressId = Long.parseLong(params.get("addressId").toString());
        String remark = (String) params.get("remark");
        List<Long> cartIds = (List<Long>) params.get("cartIds");

        // 获取收货地址
        UserAddress address = addressMapper.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("收货地址无效");
        }

        // 获取购物车商品
        List<Cart> cartList = cartMapper.selectByIds(cartIds);
        if (cartList == null || cartList.isEmpty()) {
            throw new BusinessException("购物车为空");
        }

        // 计算金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Cart cart : cartList) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product == null || product.getStatus() != 1) {
                throw new BusinessException("商品 " + cart.getProductName() + " 已下架");
            }
            if (product.getStock() < cart.getQuantity()) {
                throw new BusinessException("商品 " + cart.getProductName() + " 库存不足");
            }
            totalAmount = totalAmount.add(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
        }

        // 生成订单编号
        String orderNo = "M" + System.currentTimeMillis() + (int)(Math.random() * 1000);

        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setAddressId(addressId);
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        order.setStatus(0); // 待付款
        order.setRemark(remark);
        order.setReceiverName(address.getReceiverName());
        order.setReceiverPhone(address.getReceiverPhone());
        order.setReceiverAddress(address.getFullAddress());
        order.setDeleted(0);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.insert(order);

        // 创建订单商品
        for (Cart cart : cartList) {
            Product product = productMapper.selectById(cart.getProductId());
            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setProductId(cart.getProductId());
            item.setProductName(cart.getProductName());
            item.setProductImage(cart.getProductImage());
            item.setPrice(product.getPrice());
            item.setQuantity(cart.getQuantity());
            item.setTotalPrice(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
            item.setDeleted(0);
            item.setCreateTime(LocalDateTime.now());
            item.setUpdateTime(LocalDateTime.now());
            orderItemMapper.insert(item);

            // 扣减库存
            productMapper.updateStock(cart.getProductId(), product.getStock() - cart.getQuantity());
        }

        // 清空购物车
        cartMapper.deleteByIds(cartIds);

        return order;
    }

    @Override
    public Order getById(Long id) {
        return orderMapper.selectById(id);
    }

    @Override
    public List<Order> getList(Long userId, Integer status, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return orderMapper.selectByUserId(userId, status, offset, size);
    }

    @Override
    public void cancel(Long id, Long userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态不允许取消");
        }

        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectByOrderId(id);
        for (OrderItem item : items) {
            Product product = productMapper.selectById(item.getProductId());
            productMapper.updateStock(item.getProductId(), product.getStock() + item.getQuantity());
        }

        order.setStatus(4); // 已取消
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateStatus(id, 4);
    }

    @Override
    public void pay(Long id, Long userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态不允许支付");
        }

        order.setStatus(1); // 待发货
        order.setPayTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateStatus(id, 1);
    }

    @Override
    public void confirmReceive(Long id, Long userId) {
        Order order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException("订单状态不允许确认收货");
        }

        order.setStatus(3); // 已完成
        order.setReceiveTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateStatus(id, 3);
    }
}
