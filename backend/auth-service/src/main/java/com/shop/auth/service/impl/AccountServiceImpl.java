package com.shop.auth.service.impl;

import com.shop.auth.domain.entity.Address;
import com.shop.auth.domain.entity.User;
import com.shop.auth.domain.repository.AddressRepository;
import com.shop.auth.domain.repository.UserRepository;
import com.shop.auth.dto.AddressRequest;
import com.shop.auth.dto.AddressResponse;
import com.shop.auth.dto.UpdateProfileRequest;
import com.shop.auth.dto.UserProfileResponse;
import com.shop.auth.mapper.AuthMapper;
import com.shop.auth.service.AccountService;
import com.shop.common.exception.BusinessException;
import com.shop.common.exception.ConflictException;
import com.shop.common.exception.ErrorCode;
import com.shop.common.exception.NotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {
    private static final long MAX_ADDRESSES = 10;
    private final UserRepository users;
    private final AddressRepository addresses;
    private final AuthMapper mapper;
    private final PasswordEncoder passwords;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse profile(Long userId) {
        return mapper.toProfile(findUser(userId));
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        if (request.fullName() != null && !request.fullName().isBlank()) user.setFullName(request.fullName().trim());
        if (request.phone() != null) user.setPhone(request.phone().trim());
        if (request.gender() != null) user.setGender(request.gender().trim());
        if (request.birthDate() != null) user.setBirthDate(request.birthDate());
        if (request.avatarUrl() != null) user.setAvatarUrl(request.avatarUrl().trim());
        return mapper.toProfile(users.save(user));
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = findUser(userId);
        if (!passwords.matches(currentPassword, user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Current password is incorrect");
        }
        user.setPasswordHash(passwords.encode(newPassword));
        users.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> addresses(Long userId) {
        return addresses.findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId).stream().map(mapper::toAddress).toList();
    }

    @Override
    @Transactional
    public AddressResponse createAddress(Long userId, AddressRequest request) {
        User user = findUser(userId);
        if (addresses.countByUserId(userId) >= MAX_ADDRESSES) throw new ConflictException("At most 10 addresses are allowed");
        Address address = new Address();
        address.setUser(user);
        copy(request, address);
        boolean first = addresses.countByUserId(userId) == 0;
        address.setDefaultAddress(first || request.defaultAddress());
        if (address.isDefaultAddress()) clearDefault(userId);
        return mapper.toAddress(addresses.save(address));
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(Long userId, Long addressId, AddressRequest request) {
        Address address = findAddress(userId, addressId);
        copy(request, address);
        if (request.defaultAddress()) {
            clearDefault(userId);
            address.setDefaultAddress(true);
        }
        return mapper.toAddress(addresses.save(address));
    }

    @Override
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = findAddress(userId, addressId);
        boolean wasDefault = address.isDefaultAddress();
        addresses.delete(address);
        if (wasDefault) addresses.findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId).stream().findFirst()
            .ifPresent(next -> next.setDefaultAddress(true));
    }

    @Override
    @Transactional
    public AddressResponse setDefaultAddress(Long userId, Long addressId) {
        Address address = findAddress(userId, addressId);
        clearDefault(userId);
        address.setDefaultAddress(true);
        return mapper.toAddress(addresses.save(address));
    }

    private User findUser(Long userId) {
        return users.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
    }

    private Address findAddress(Long userId, Long addressId) {
        return addresses.findByIdAndUserId(addressId, userId)
            .orElseThrow(() -> new NotFoundException("Address not found"));
    }

    private void clearDefault(Long userId) {
        addresses.findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId)
            .forEach(address -> address.setDefaultAddress(false));
    }

    private void copy(AddressRequest request, Address address) {
        address.setReceiverName(request.receiverName().trim());
        address.setPhone(request.phone().trim());
        address.setProvince(request.province().trim());
        address.setDistrict(request.district().trim());
        address.setWard(request.ward().trim());
        address.setStreet(request.street().trim());
    }
}
