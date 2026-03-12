package com.miniapp.mapper;

import com.miniapp.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface ProductMapper {
    List<Product> selectList(@Param("categoryId") Long categoryId, @Param("brandId") Long brandId,
                             @Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);
    List<Product> selectRecommend();
    Product selectById(@Param("id") Long id);
    int insert(Product product);
    int update(Product product);
    int deleteById(@Param("id") Long id);
    int updateStock(@Param("id") Long id, @Param("stock") Integer stock);
}
