package com.miniapp.mapper;

import com.miniapp.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 收货地址 Mapper
 */
@Mapper
public interface UserAddressMapper {

    /**
     * 根据用户ID查询地址列表
     */
    List<UserAddress> selectByUserId(@Param("userId") Long userId);

    /**
     * 根据ID查询
     */
    UserAddress selectById(@Param("id") Long id);

    /**
     * 插入地址
     */
    int insert(UserAddress address);

    /**
     * 更新地址
     */
    int update(UserAddress address);

    /**
     * 删除地址
     */
    int deleteById(@Param("id") Long id);

    /**
     * 清除用户默认地址
     */
    int clearDefault(@Param("userId") Long userId);
}
