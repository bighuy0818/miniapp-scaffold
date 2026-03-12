package com.miniapp.mapper;

import com.miniapp.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CartMapper {
    List<Cart> selectByUserId(@Param("userId") Long userId);
    Cart selectById(@Param("id") Long id);
    Cart selectByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);
    List<Cart> selectByIds(@Param("ids") List<Long> ids);
    int insert(Cart cart);
    int updateQuantity(@Param("id") Long id, @Param("quantity") Integer quantity);
    int deleteById(@Param("id") Long id);
    int deleteByIds(@Param("ids") List<Long> ids);
    int deleteByUserId(@Param("userId") Long userId);
}
