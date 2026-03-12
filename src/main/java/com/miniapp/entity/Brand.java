package com.miniapp.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 品牌
 */
public class Brand implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;           // 品牌名称
    private String logo;           // 品牌logo
    private String description;    // 描述
    private Integer sort;          // 排序
    private Integer status;        // 状态 0禁用 1正常
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public Brand() {
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLogo() { return logo; }
    public void setLogo(String logo) { this.logo = logo; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getDeleted() { return deleted; }
    public void setDeleted(Integer deleted) { this.deleted = deleted; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
