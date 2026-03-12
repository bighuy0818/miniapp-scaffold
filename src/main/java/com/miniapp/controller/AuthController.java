package com.miniapp.controller;

import com.miniapp.common.Result;
import com.miniapp.config.JwtUtils;
import com.miniapp.entity.User;
import com.miniapp.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证控制器 (仅用于管理后台，小程序用户走微信登录)
 */
@RestController
@RequestMapping("/auth")
@Tag(name = "认证管理")
public class AuthController {

    private final UserService userService;
    private final JwtUtils jwtUtils;

    public AuthController(UserService userService, JwtUtils jwtUtils) {
        this.userService = userService;
        this.jwtUtils = jwtUtils;
    }

    /**
     * 管理员登录 (用户名密码)
     * 小程序用户请使用 /auth/wechat/login
     */
    @PostMapping("/login")
    @Operation(summary = "管理员登录 (小程序用户请使用微信登录)")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        if (username == null || username.isBlank()) {
            return Result.error(400, "用户名不能为空");
        }
        if (password == null || password.isBlank()) {
            return Result.error(400, "密码不能为空");
        }

        // 查询用户
        User user = userService.getByUsername(username);
        if (user == null) {
            return Result.error(401, "用户名或密码错误");
        }

        // 简单密码验证 (生产环境应加密存储)
        if (!password.equals("admin123")) {
            return Result.error(401, "用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() != 1) {
            return Result.error(403, "账号已被禁用");
        }

        // 生成 Token
        String token = jwtUtils.generateToken(user.getId().toString());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());

        return Result.success("登录成功", data);
    }

    /**
     * 创建管理员账号
     */
    @PostMapping("/register")
    @Operation(summary = "创建管理员账号")
    public Result<String> register(@RequestBody User user) {
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            return Result.error(400, "用户名不能为空");
        }

        // 检查用户名是否存在
        User existUser = userService.getByUsername(user.getUsername());
        if (existUser != null) {
            return Result.error(400, "用户名已存在");
        }

        user.setStatus(1);
        user.setDeleted(0);
        userService.update(user);
        
        return Result.success("创建成功", null);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息")
    public Result<User> getUserInfo(@RequestAttribute("username") String username) {
        try {
            Long userId = Long.parseLong(username);
            User user = userService.getById(userId);
            if (user == null) {
                return Result.error(404, "用户不存在");
            }
            return Result.success(user);
        } catch (Exception e) {
            return Result.error(400, "无效的用户ID");
        }
    }
}
