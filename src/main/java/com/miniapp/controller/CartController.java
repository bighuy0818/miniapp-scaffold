package com.miniapp.controller;

import com.miniapp.common.Result;
import com.miniapp.entity.Cart;
import com.miniapp.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cart")
@Tag(name = "购物车")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping("/list")
    @Operation(summary = "购物车列表")
    public Result<List<Cart>> list(@RequestAttribute("username") String userId) {
        return Result.success(cartService.getList(Long.parseLong(userId)));
    }

    @PostMapping("/add")
    @Operation(summary = "加入购物车")
    public Result<String> add(@RequestBody Map<String, Object> params,
                              @RequestAttribute("username") String userId) {
        Long productId = Long.parseLong(params.get("productId").toString());
        Integer quantity = Integer.parseInt(params.get("quantity").toString());
        cartService.add(Long.parseLong(userId), productId, quantity);
        return Result.success("添加成功");
    }

    @PutMapping("/quantity/{id}")
    @Operation(summary = "更新数量")
    public Result<String> updateQuantity(@PathVariable Long id,
                                          @RequestBody Map<String, Integer> params,
                                          @RequestAttribute("username") String userId) {
        cartService.updateQuantity(id, Long.parseLong(userId), params.get("quantity"));
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除商品")
    public Result<String> delete(@PathVariable Long id,
                                  @RequestAttribute("username") String userId) {
        cartService.delete(id, Long.parseLong(userId));
        return Result.success("删除成功");
    }

    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车")
    public Result<String> clear(@RequestAttribute("username") String userId) {
        cartService.clear(Long.parseLong(userId));
        return Result.success("清空成功");
    }
}
