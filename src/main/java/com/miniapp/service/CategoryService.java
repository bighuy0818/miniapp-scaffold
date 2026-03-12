package com.miniapp.service;

import com.miniapp.entity.Category;
import java.util.List;

public interface CategoryService {
    List<Category> getList();
    List<Category> getChildren(Long parentId);
    Category getById(Long id);
    void add(Category category);
    void update(Category category);
    void delete(Long id);
}
