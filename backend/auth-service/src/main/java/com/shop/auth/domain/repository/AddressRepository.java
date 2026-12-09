package com.shop.auth.domain.repository;

import com.shop.auth.domain.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {
    java.util.List<Address> findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(Long userId);
    java.util.Optional<Address> findByIdAndUserId(Long id, Long userId);
    long countByUserId(Long userId);
}
