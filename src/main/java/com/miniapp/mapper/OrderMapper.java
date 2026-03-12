package com.miniapp.mapper;

import com.miniapp.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface OrderMapper {
    Order selectById(@Param("id") Long id);
    List<Order> selectByUserId(@Param("userId") Long userId, @Param("status") Integer status,
                               @Param("offset") int offset, @Param("limit") int limit);
    int insert(Order order);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}
