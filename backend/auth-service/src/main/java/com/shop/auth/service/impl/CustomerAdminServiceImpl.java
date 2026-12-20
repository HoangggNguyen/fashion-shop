package com.shop.auth.service.impl;

import com.shop.auth.domain.enums.Role;
import com.shop.auth.domain.enums.UserStatus;
import com.shop.auth.domain.repository.UserRepository;
import com.shop.auth.dto.CustomerSummaryResponse;
import com.shop.auth.dto.UpdateUserStatusRequest;
import com.shop.auth.dto.UserProfileResponse;
import com.shop.auth.mapper.AuthMapper;
import com.shop.auth.service.CustomerAdminService;
import com.shop.common.api.PageResponse;
import com.shop.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerAdminServiceImpl implements CustomerAdminService {
    private static final int MAX_PAGE_SIZE = 100;

    private final UserRepository users;
    private final AuthMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CustomerSummaryResponse> listCustomers(String email, UserStatus status, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        Specification<com.shop.auth.domain.entity.User> filter = (root, query, builder) -> builder.equal(root.get("role"), Role.CUSTOMER);
        if (email != null && !email.isBlank()) {
            String emailQuery = "%" + email.trim().toLowerCase() + "%";
            filter = filter.and((root, query, builder) -> builder.like(builder.lower(root.get("email")), emailQuery));
        }
        if (status != null) filter = filter.and((root, query, builder) -> builder.equal(root.get("status"), status));
        var customers = users.findAll(filter,
            PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(customers.map(mapper::toCustomerSummary));
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCustomer(Long id) {
        return mapper.toProfile(users.findById(id).filter(user -> user.getRole() == Role.CUSTOMER)
            .orElseThrow(() -> new NotFoundException("Customer not found")));
    }

    @Override
    @Transactional
    public UserProfileResponse changeStatus(Long id, UpdateUserStatusRequest request) {
        var user = users.findById(id).filter(candidate -> candidate.getRole() == Role.CUSTOMER)
            .orElseThrow(() -> new NotFoundException("Customer not found"));
        user.setStatus(request.status());
        return mapper.toProfile(users.save(user));
    }
}
