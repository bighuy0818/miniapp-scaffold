package com.miniapp.service;

import com.miniapp.entity.User;

/**
 * 用户 Service 接口
 */
public interface UserService {

    /**
     * 根据用户名查询用户
     */
    User getByUsername(String username);

    /**
     * 根据ID查询用户
     */
    User getById(Long id);

    /**
     * 根据微信 openid 查询用户
     */
    User getByOpenid(String openid);

    /**
     * 根据手机号查询用户
     */
    User getByPhone(String phone);

    /**
     * 创建或更新微信用户
     */
    User saveOrUpdateWechatUser(User user);

    /**
     * 更新用户信息
     */
    void update(User user);

    /**
     * 删除用户
     */
    void delete(Long id);
}
