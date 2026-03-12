package com.miniapp.service.impl;

import com.miniapp.common.BusinessException;
import com.miniapp.entity.UserAddress;
import com.miniapp.mapper.UserAddressMapper;
import com.miniapp.service.UserAddressService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 收货地址 Service 实现
 */
@Service
public class UserAddressServiceImpl implements UserAddressService {

    private final UserAddressMapper addressMapper;

    public UserAddressServiceImpl(UserAddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }

    @Override
    public List<UserAddress> getList(Long userId) {
        return addressMapper.selectByUserId(userId);
    }

    @Override
    public UserAddress getById(Long id) {
        return addressMapper.selectById(id);
    }

    @Override
    public void add(UserAddress address, Long userId) {
        address.setUserId(userId);
        address.setDeleted(0);
        address.setCreateTime(LocalDateTime.now());
        address.setUpdateTime(LocalDateTime.now());

        // 如果是第一个地址，设为默认
        List<UserAddress> list = addressMapper.selectByUserId(userId);
        if (list == null || list.isEmpty()) {
            address.setIsDefault(1);
        } else if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            // 清除其他默认地址
            addressMapper.clearDefault(userId);
        }

        addressMapper.insert(address);
    }

    @Override
    public void update(UserAddress address) {
        UserAddress exist = addressMapper.selectById(address.getId());
        if (exist == null) {
            throw new BusinessException("地址不存在");
        }

        address.setUpdateTime(LocalDateTime.now());

        // 如果设为默认，清除其他默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            addressMapper.clearDefault(exist.getUserId());
        }

        addressMapper.update(address);
    }

    @Override
    public void delete(Long id) {
        addressMapper.deleteById(id);
    }

    @Override
    public void setDefault(Long id, Long userId) {
        UserAddress address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }

        // 清除所有默认
        addressMapper.clearDefault(userId);

        // 设为默认
        address.setIsDefault(1);
        address.setUpdateTime(LocalDateTime.now());
        addressMapper.update(address);
    }
}
