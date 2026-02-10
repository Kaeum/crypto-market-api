package com.cryptomarket.storage.repository;

import com.cryptomarket.storage.entity.ApiKeyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKeyEntity, String> {

    Optional<ApiKeyEntity> findByKeyIdAndEnabledTrue(String keyId);
}
