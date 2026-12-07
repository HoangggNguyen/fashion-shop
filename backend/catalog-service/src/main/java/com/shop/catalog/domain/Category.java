package com.shop.catalog.domain;

import com.shop.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name="categories") @Getter @Setter
public class Category extends BaseEntity {
    @Column(nullable=false) private String name;
    @Column(nullable=false, unique=true) private String slug;
    @Column(name="parent_id") private Long parentId;
    @Column(name="sort_order", nullable=false) private Integer sortOrder = 0;
    @Column(nullable=false) private boolean active = true;
}
