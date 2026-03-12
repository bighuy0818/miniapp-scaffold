package com.miniapp.controller;

import com.miniapp.common.Result;
import com.miniapp.config.JwtUtils;
import com.miniapp.entity.User;
import com.miniapp.service.UserService;
import com.miniapp.util.WeChatUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信登录控制器
 */
@RestController
@RequestMapping("/auth/wechat")
@Tag(name = "微信登录")
public class WeChatLoginController {

    private static final Logger log = LoggerFactory.getLogger(WeChatLoginController.class);

    private final UserService userService;
    private final JwtUtils jwtUtils;
    private final WeChatUtil weChatUtil;

    @Value("${wechat.appid}")
    private String appid;

    public WeChatLoginController(UserService userService, JwtUtils jwtUtils, WeChatUtil weChatUtil) {
        this.userService = userService;
        this.jwtUtils = jwtUtils;
        this.weChatUtil = weChatUtil;
    }

    /**
     * 微信登录 (通过 code 获取 openid)
     */
    @GetMapping("/login")
    @Operation(summary = "微信登录 (code 登录)")
    public Result<Map<String, Object>> wechatLogin(@RequestParam("code") String code) {
        try {
            // 1. 调用微信 API 获取 openid
            Map<String, String> session = weChatUtil.code2Session(code);
            String openid = session.get("openid");
            String unionid = session.get("unionid");

            if (openid == null || openid.isBlank()) {
                return Result.error(400, "获取 openid 失败");
            }

            // 2. 查询或创建用户
            User user = userService.getByOpenid(openid);
            boolean isNewUser = (user == null);

            if (user == null) {
                // 首次登录，创建用户
                user = new User();
                user.setOpenid(openid);
                user.setUnionid(unionid);
                user.setNickname("微信用户");
                user = userService.saveOrUpdateWechatUser(user);
            }

            // 3. 检查用户状态
            if (user.getStatus() != 1) {
                return Result.error(403, "账号已被禁用");
            }

            // 4. 生成 Token
            String token = jwtUtils.generateToken(user.getId().toString());

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("userId", user.getId());
            data.put("openid", openid);
            data.put("isNewUser", isNewUser);
            data.put("hasPhone", user.getPhone() != null && !user.getPhone().isBlank());

            String message = isNewUser ? "微信登录成功 (新用户)" : "微信登录成功";
            return Result.success(message, data);

        } catch (Exception e) {
            log.error("微信登录失败", e);
            return Result.error(500, "微信登录失败: " + e.getMessage());
        }
    }

    /**
     * 手机号快捷登录 (通过微信获取手机号)
     */
    @PostMapping("/phone/login")
    @Operation(summary = "手机号快捷登录")
    public Result<Map<String, Object>> phoneLogin(@RequestBody Map<String, String> params) {
        String phoneCode = params.get("phoneCode");
        String code = params.get("code"); // 可选，用于获取 session_key 解密手机号

        if (phoneCode == null || phoneCode.isBlank()) {
            return Result.error(400, "手机号授权码不能为空");
        }

        try {
            String phoneNumber = null;
            String openid = null;

            // 方式1: 使用手机号 API (需要 access_token)
            // 这里先使用简化方式: 通过 code 获取 openid，然后绑定手机号
            if (code != null && !code.isBlank()) {
                // 获取 session
                Map<String, String> session = weChatUtil.code2Session(code);
                openid = session.get("openid");
                
                // TODO: 使用手机号解密 API (需要 access_token)
                // 这里暂时用模拟方式
            }

            // 2. 根据手机号查询用户
            if (phoneNumber != null) {
                User existUser = userService.getByPhone(phoneNumber);
                if (existUser != null) {
                    // 已注册用户，直接登录
                    String token = jwtUtils.generateToken(existUser.getId().toString());
                    
                    Map<String, Object> data = new HashMap<>();
                    data.put("token", token);
                    data.put("userId", existUser.getId());
                    data.put("phone", phoneNumber);
                    data.put("isNewUser", false);
                    
                    return Result.success("手机号登录成功", data);
                }
            }

            // 3. 新用户，创建账号
            User newUser = new User();
            newUser.setPhone(phoneNumber);
            newUser.setOpenid(openid);
            newUser.setNickname("手机用户");
            newUser = userService.saveOrUpdateWechatUser(newUser);

            String token = jwtUtils.generateToken(newUser.getId().toString());

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("userId", newUser.getId());
            data.put("phone", phoneNumber);
            data.put("isNewUser", true);

            return Result.success("手机号登录成功", data);

        } catch (Exception e) {
            log.error("手机号登录失败", e);
            return Result.error(500, "手机号登录失败: " + e.getMessage());
        }
    }

    /**
     * 绑定手机号 (用户授权后绑定)
     */
    @PostMapping("/bind/phone")
    @Operation(summary = "绑定手机号")
    public Result<String> bindPhone(@RequestAttribute("username") String username,
                                    @RequestBody Map<String, String> params) {
        String phoneCode = params.get("phoneCode");
        
        if (phoneCode == null || phoneCode.isBlank()) {
            return Result.error(400, "手机号授权码不能为空");
        }

        try {
            // TODO: 使用微信手机号解密 API
            // 这里需要 access_token，暂时模拟
            String phoneNumber = "138" + String.format("%04d", System.currentTimeMillis() % 10000);

            // 检查手机号是否已被绑定
            User existUser = userService.getByPhone(phoneNumber);
            if (existUser != null && !existUser.getId().toString().equals(username)) {
                return Result.error(400, "该手机号已被其他账号绑定");
            }

            // 绑定手机号
            User user = userService.getById(Long.parseLong(username));
            if (user != null) {
                user.setPhone(phoneNumber);
                userService.update(user);
            }

            return Result.success("手机号绑定成功", null);

        } catch (Exception e) {
            log.error("绑定手机号失败", e);
            return Result.error(500, "绑定手机号失败: " + e.getMessage());
        }
    }

    /**
     * 手机号实时验证
     */
    @PostMapping("/verify/phone")
    @Operation(summary = "手机号实时验证")
    public Result<Map<String, Object>> verifyPhone(@RequestBody Map<String, String> params) {
        String phoneNumber = params.get("phoneNumber");
        
        if (phoneNumber == null || phoneNumber.isBlank()) {
            return Result.error(400, "手机号不能为空");
        }

        try {
            User user = userService.getByPhone(phoneNumber);
            
            Map<String, Object> data = new HashMap<>();
            data.put("isRegistered", user != null);
            data.put("phoneNumber", phoneNumber);
            
            if (user != null) {
                data.put("userId", user.getId());
                data.put("nickname", user.getNickname());
            }

            return Result.success(data);

        } catch (Exception e) {
            log.error("手机号验证失败", e);
            return Result.error(500, "手机号验证失败: " + e.getMessage());
        }
    }

    /**
     * 更新用户基本信息 (昵称、头像)
     */
    @PostMapping("/update/info")
    @Operation(summary = "更新用户信息")
    public Result<String> updateUserInfo(@RequestAttribute("username") String username,
                                         @RequestBody User updateUser) {
        try {
            Long userId = Long.parseLong(username);
            User user = userService.getById(userId);
            
            if (user == null) {
                return Result.error(404, "用户不存在");
            }

            // 只更新允许的字段
            if (updateUser.getNickname() != null) {
                user.setNickname(updateUser.getNickname());
            }
            if (updateUser.getAvatar() != null && !updateUser.getAvatar().isEmpty()) {
                user.setAvatar(updateUser.getAvatar());
            }
            if (updateUser.getGender() != null) {
                user.setGender(updateUser.getGender());
            }

            userService.update(user);
            log.info("用户 {} 更新信息成功", userId);
            return Result.success("更新成功", null);

        } catch (Exception e) {
            log.error("更新用户信息失败", e);
            return Result.error(500, "更新用户信息失败: " + e.getMessage());
        }
    }
}
