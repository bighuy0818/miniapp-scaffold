package com.miniapp.service.impl;

import com.miniapp.common.BusinessException;
import com.miniapp.entity.User;
import com.miniapp.mapper.UserMapper;
import com.miniapp.service.UserService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 用户 Service 实现
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public User getByOpenid(String openid) {
        return userMapper.selectByOpenid(openid);
    }

    @Override
    public User getByPhone(String phone) {
        return userMapper.selectByPhone(phone);
    }

    @Override
    public User saveOrUpdateWechatUser(User user) {
        User existUser = userMapper.selectByOpenid(user.getOpenid());
        
        if (existUser != null) {
            // 更新现有用户
            user.setId(existUser.getId());
            user.setUpdateTime(LocalDateTime.now());
            userMapper.update(user);
            user = userMapper.selectById(existUser.getId());
        } else {
            // 创建新用户
            user.setStatus(1);
            user.setDeleted(0);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userMapper.insert(user);
        }
        
        return user;
    }

    @Override
    public void update(User user) {
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
    }

    @Override
    public void delete(Long id) {
        userMapper.deleteById(id);
    }
}
