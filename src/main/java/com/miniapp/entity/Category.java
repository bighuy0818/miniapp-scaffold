package com.miniapp.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商品分类
 */
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;           // 分类名称
    private Long parentId;         // 父分类ID (0为顶级)
    private Integer level;         // 层级 (1/2/3)
    private Integer sort;          // 排序
    private String icon;           // 图标
    private Integer status;        // 状态 0禁用 1正常
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Category() {
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public Integer getLevel() { return level; }
    public void setLevel(Integer level) { this.level = level; }
    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
