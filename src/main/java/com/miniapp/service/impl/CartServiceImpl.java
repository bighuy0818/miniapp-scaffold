package com.miniapp.service.impl;

import com.miniapp.common.BusinessException;
import com.miniapp.entity.Cart;
import com.miniapp.entity.Product;
import com.miniapp.mapper.CartMapper;
import com.miniapp.mapper.ProductMapper;
import com.miniapp.service.CartService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;

    public CartServiceImpl(CartMapper cartMapper, ProductMapper productMapper) {
        this.cartMapper = cartMapper;
        this.productMapper = productMapper;
    }

    @Override
    public List<Cart> getList(Long userId) {
        return cartMapper.selectByUserId(userId);
    }

    @Override
    public void add(Long userId, Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (product.getStatus() != 1) {
            throw new BusinessException("商品已下架");
        }
        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }

        // 检查购物车是否已存在
        Cart existCart = cartMapper.selectByUserAndProduct(userId, productId);
        if (existCart != null) {
            // 更新数量
            int newQuantity = existCart.getQuantity() + quantity;
            if (product.getStock() < newQuantity) {
                throw new BusinessException("库存不足");
            }
            existCart.setQuantity(newQuantity);
            existCart.setUpdateTime(LocalDateTime.now());
            cartMapper.updateQuantity(existCart.getId(), newQuantity);
        } else {
            // 新增
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setProductName(product.getName());
            cart.setProductImage(product.getMainImage());
            cart.setQuantity(quantity);
            cart.setDeleted(0);
            cart.setCreateTime(LocalDateTime.now());
            cart.setUpdateTime(LocalDateTime.now());
            cartMapper.insert(cart);
        }
    }

    @Override
    public void updateQuantity(Long id, Long userId, Integer quantity) {
        Cart cart = cartMapper.selectById(id);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车商品不存在");
        }
        if (quantity <= 0) {
            cartMapper.deleteById(id);
        } else {
            cartMapper.updateQuantity(id, quantity);
        }
    }

    @Override
    public void delete(Long id, Long userId) {
        Cart cart = cartMapper.selectById(id);
        if (cart != null && cart.getUserId().equals(userId)) {
            cartMapper.deleteById(id);
        }
    }

    @Override
    public void clear(Long userId) {
        cartMapper.deleteByUserId(userId);
    }
}
