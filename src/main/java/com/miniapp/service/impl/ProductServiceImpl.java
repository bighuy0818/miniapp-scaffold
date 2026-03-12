package com.miniapp.service.impl;

import com.miniapp.common.BusinessException;
import com.miniapp.entity.Product;
import com.miniapp.mapper.ProductMapper;
import com.miniapp.service.ProductService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    @Override
    public List<Product> getList(Long categoryId, Long brandId, String keyword, Integer page, Integer size) {
        int offset = (page - 1) * size;
        return productMapper.selectList(categoryId, brandId, keyword, offset, size);
    }

    @Override
    public List<Product> getRecommendList() {
        return productMapper.selectRecommend();
    }

    @Override
    public Product getById(Long id) {
        return productMapper.selectById(id);
    }

    @Override
    public void add(Product product) {
        product.setDeleted(0);
        product.setStatus(1);
        product.setSaleCount(0);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        productMapper.insert(product);
    }

    @Override
    public void update(Product product) {
        if (productMapper.selectById(product.getId()) == null) {
            throw new BusinessException("商品不存在");
        }
        product.setUpdateTime(LocalDateTime.now());
        productMapper.update(product);
    }

    @Override
    public void delete(Long id) {
        productMapper.deleteById(id);
    }

    @Override
    public void updateStock(Long id, Integer quantity) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        int newStock = product.getStock() + quantity;
        if (newStock < 0) {
            throw new BusinessException("库存不足");
        }
        product.setStock(newStock);
        product.setUpdateTime(LocalDateTime.now());
        productMapper.updateStock(id, newStock);
    }
}
