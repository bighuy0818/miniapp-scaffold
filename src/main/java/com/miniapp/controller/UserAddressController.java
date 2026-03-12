package com.miniapp.controller;

import com.miniapp.common.Result;
import com.miniapp.entity.UserAddress;
import com.miniapp.service.UserAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收货地址控制器
 */
@RestController
@RequestMapping("/address")
@Tag(name = "收货地址")
public class UserAddressController {

    private final UserAddressService addressService;

    public UserAddressController(UserAddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping("/list")
    @Operation(summary = "获取地址列表")
    public Result<List<UserAddress>> list(@RequestAttribute("username") String userId) {
        Long uid = Long.parseLong(userId);
        return Result.success(addressService.getList(uid));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取地址详情")
    public Result<UserAddress> get(@PathVariable Long id,
                                   @RequestAttribute("username") String userId) {
        UserAddress address = addressService.getById(id);
        if (address == null) {
            return Result.error(404, "地址不存在");
        }
        if (!address.getUserId().equals(Long.parseLong(userId))) {
            return Result.error(403, "无权限");
        }
        return Result.success(address);
    }

    @PostMapping
    @Operation(summary = "新增地址")
    public Result<String> add(@RequestBody UserAddress address,
                              @RequestAttribute("username") String userId) {
        addressService.add(address, Long.parseLong(userId));
        return Result.success("添加成功");
    }

    @PutMapping
    @Operation(summary = "更新地址")
    public Result<String> update(@RequestBody UserAddress address,
                                 @RequestAttribute("username") String userId) {
        if (address.getId() == null) {
            return Result.error(400, "地址ID不能为空");
        }
        addressService.update(address);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除地址")
    public Result<String> delete(@PathVariable Long id,
                                 @RequestAttribute("username") String userId) {
        addressService.delete(id);
        return Result.success("删除成功");
    }

    @PutMapping("/default/{id}")
    @Operation(summary = "设为默认地址")
    public Result<String> setDefault(@PathVariable Long id,
                                     @RequestAttribute("username") String userId) {
        addressService.setDefault(id, Long.parseLong(userId));
        return Result.success("设置成功");
    }
}
