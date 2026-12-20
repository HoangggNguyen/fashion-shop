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

@Component
public class CouponPricingClient {
    private final RestClient client;

    public CouponPricingClient(RestClient.Builder builder, @Value("${app.promotion-url:http://localhost:8085}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    public BigDecimal discount(String code, BigDecimal subtotal, BigDecimal shippingFee) {
        try {
            ApiResponse<Validation> response = client.post().uri("/api/v1/coupons/validate")
                .body(new ValidationRequest(code, subtotal, shippingFee)).retrieve()
                .body(new ParameterizedTypeReference<>() { });
            if (response == null || response.data() == null || !response.data().valid()) {
                throw new BusinessException(ErrorCode.COUPON_INVALID, response != null && response.data() != null ? response.data().message() : "Mã ưu đãi không hợp lệ.");
            }
            return response.data().discountAmount();
        } catch (RestClientException exception) {
            throw new BusinessException(ErrorCode.UPSTREAM_ERROR, "Không thể xác thực mã ưu đãi.");
        }
    }

    private record ValidationRequest(String code, BigDecimal subtotal, BigDecimal shippingFee) { }
    private record Validation(boolean valid, String code, BigDecimal discountAmount, String message) { }
}
