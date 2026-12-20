package com.shop.order.service;

import com.shop.common.api.ApiResponse;
import com.shop.common.exception.BusinessException;
import com.shop.common.exception.ErrorCode;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class CatalogPricingClient {
    private final RestClient client;

    public CatalogPricingClient(RestClient.Builder builder, @Value("${app.catalog-url:http://localhost:8082}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public ProductPrice getActiveProduct(String slug) {
        try {
            ApiResponse<ProductPrice> response = client.get().uri("/api/v1/products/{slug}", slug).retrieve()
                .body(new ParameterizedTypeReference<>() { });
            if (response == null || response.data() == null || !"ACTIVE".equalsIgnoreCase(response.data().status())) {
                throw new BusinessException(ErrorCode.ITEM_UNAVAILABLE, "Sản phẩm không còn kinh doanh: " + slug);
            }
            return response.data();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) throw new BusinessException(ErrorCode.ITEM_UNAVAILABLE, "Không tìm thấy sản phẩm: " + slug);
            throw new BusinessException(ErrorCode.UPSTREAM_ERROR, "Catalog service không thể xác nhận sản phẩm.");
        } catch (RestClientException ex) {
            throw new BusinessException(ErrorCode.UPSTREAM_ERROR, "Không kết nối được Catalog service.");
        }
    }

    public record ProductPrice(Long id, String name, String slug, BigDecimal basePrice, BigDecimal salePrice, String status) { }
}
