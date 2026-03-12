package com.miniapp.mapper;

import com.miniapp.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface CategoryMapper {
    List<Category> selectList();
    List<Category> selectByParentId(@Param("parentId") Long parentId);
    Category selectById(@Param("id") Long id);
    int insert(Category category);
    int update(Category category);
    int deleteById(@Param("id") Long id);
}
