package com.miniapp.controller;

import com.miniapp.common.Result;
import com.miniapp.entity.Category;
import com.miniapp.entity.Product;
import com.miniapp.service.CategoryService;
import com.miniapp.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
@Tag(name = "商品管理")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/list")
    @Operation(summary = "商品列表")
    public Result<List<Product>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(productService.getList(categoryId, brandId, keyword, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "商品详情")
    public Result<Product> get(@PathVariable Long id) {
        Product product = productService.getById(id);
        if (product == null) {
            return Result.error(404, "商品不存在");
        }
        return Result.success(product);
    }

    @GetMapping("/category/tree")
    @Operation(summary = "分类树")
    public Result<List<Category>> categoryTree() {
        return Result.success(categoryService.getList());
    }

    @GetMapping("/home")
    @Operation(summary = "首页推荐商品")
    public Result<List<Product>> home() {
        return Result.success(productService.getRecommendList());
    }
}
