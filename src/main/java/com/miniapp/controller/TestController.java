package com.miniapp.controller;

import com.miniapp.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 测试控制器
 */
@RestController
@RequestMapping("/test")
@Tag(name = "测试接口")
public class TestController {

    @GetMapping("/hello")
    @Operation(summary = "Hello 接口")
    public Result<String> hello() {
        return Result.success("Hello, MiniApp Scaffold!");
    }

    @GetMapping("/health")
    @Operation(summary = "健康检查")
    public Result<Map<String, Object>> health() {
        return Result.success(Map.of(
                "status", "UP",
                "message", "服务运行正常"
        ));
    }
}
