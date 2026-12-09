package com.shop.catalog.service;

import com.shop.catalog.domain.*;
import com.shop.catalog.dto.ProductWriteRequest;
import com.shop.common.exception.NotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service @RequiredArgsConstructor @Transactional(readOnly=true)
public class CatalogService {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final BrandRepository brands;

    public Page<Product> products(int page, int size, Long categoryId) {
        var pageable = PageRequest.of(Math.max(page,0), Math.min(Math.max(size,1),100), Sort.by(Sort.Direction.DESC,"createdAt"));
        return categoryId == null ? products.findByDeletedFalseAndStatus("ACTIVE",pageable)
                : products.findByDeletedFalseAndStatusAndCategoryId("ACTIVE",categoryId,pageable);
    }
    public Product bySlug(String slug) { return products.findBySlugAndDeletedFalse(slug).orElseThrow(() -> new NotFoundException("Product not found")); }
    public List<Category> categories() { return categories.findByActiveTrueOrderBySortOrderAscNameAsc(); }
    public List<Brand> brands() { return brands.findByActiveTrueOrderByNameAsc(); }
    @Transactional public Product create(ProductWriteRequest input) { return save(new Product(), input); }
    @Transactional public Product update(Long id, ProductWriteRequest input) {
        Product product = products.findById(id).filter(p -> !p.isDeleted()).orElseThrow(() -> new NotFoundException("Product not found"));
        return save(product,input);
    }
    @Transactional public void delete(Long id) {
        Product product = products.findById(id).orElseThrow(() -> new NotFoundException("Product not found"));
        product.setDeleted(true); product.setStatus("INACTIVE");
    }
    private Product save(Product p, ProductWriteRequest i) {
        if (!categories.existsById(i.categoryId())) throw new NotFoundException("Category not found");
        p.setName(i.name().trim()); p.setSlug(i.slug().trim().toLowerCase()); p.setDescription(i.description());
        p.setCategoryId(i.categoryId()); p.setBrandId(i.brandId()); p.setGender(i.gender().toUpperCase());
        p.setBasePrice(i.basePrice()); p.setSalePrice(i.salePrice()); p.setStatus(i.status().toUpperCase()); p.setMaterial(i.material());
        return products.save(p);
    }
}
