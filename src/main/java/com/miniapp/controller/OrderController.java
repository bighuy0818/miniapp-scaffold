package com.miniapp.controller;

import com.miniapp.common.Result;
import com.miniapp.entity.Order;
import com.miniapp.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/order")
@Tag(name = "订单管理")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/create")
    @Operation(summary = "创建订单")
    public Result<Order> create(@RequestBody Map<String, Object> params,
                                @RequestAttribute("username") String userId) {
        Order order = orderService.create(Long.parseLong(userId), params);
        return Result.success(order);
    }

    @GetMapping("/{id}")
    @Operation(summary = "订单详情")
    public Result<Order> get(@PathVariable Long id,
                             @RequestAttribute("username") String userId) {
        Order order = orderService.getById(id);
        if (order == null || !order.getUserId().equals(Long.parseLong(userId))) {
            return Result.error(403, "无权限");
        }
        return Result.success(order);
    }

    @GetMapping("/list")
    @Operation(summary = "订单列表")
    public Result<List<Order>> list(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestAttribute("username") String userId) {
        List<Order> list = orderService.getList(Long.parseLong(userId), status, page, size);
        return Result.success(list);
    }

    @PutMapping("/cancel/{id}")
    @Operation(summary = "取消订单")
    public Result<String> cancel(@PathVariable Long id,
                                 @RequestAttribute("username") String userId) {
        orderService.cancel(id, Long.parseLong(userId));
        return Result.success("取消成功");
    }

    @PutMapping("/pay/{id}")
    @Operation(summary = "支付订单")
    public Result<String> pay(@PathVariable Long id,
                              @RequestAttribute("username") String userId) {
        orderService.pay(id, Long.parseLong(userId));
        return Result.success("支付成功");
    }

    @PutMapping("/receive/{id}")
    @Operation(summary = "确认收货")
    public Result<String> confirmReceive(@PathVariable Long id,
                                         @RequestAttribute("username") String userId) {
        orderService.confirmReceive(id, Long.parseLong(userId));
        return Result.success("确认成功");
    }
}
