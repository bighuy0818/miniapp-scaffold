package com.miniapp.service;

import com.miniapp.entity.UserAddress;
import java.util.List;

/**
 * 收货地址 Service 接口
 */
public interface UserAddressService {

    /**
     * 获取用户地址列表
     */
    List<UserAddress> getList(Long userId);

    /**
     * 获取地址详情
     */
    UserAddress getById(Long id);

    /**
     * 新增收地址
     */
    void add(UserAddress address, Long userId);

    /**
     * 更新地址
     */
    void update(UserAddress address);

    /**
     * 删除地址
     */
    void delete(Long id);

    /**
     * 设置默认地址
     */
    void setDefault(Long id, Long userId);
}
