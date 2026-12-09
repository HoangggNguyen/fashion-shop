package com.shop.catalog.domain;

import com.shop.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity @Table(name="brands") @Getter @Setter
public class Brand extends BaseEntity {
    @Column(nullable=false) private String name;
    @Column(nullable=false, unique=true) private String slug;
    @Column(name="logo_url") private String logoUrl;
    @Column(nullable=false) private boolean active = true;
}
