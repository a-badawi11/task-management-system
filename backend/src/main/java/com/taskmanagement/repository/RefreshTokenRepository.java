package com.taskmanagement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.taskmanagement.entity.RefreshToken;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

	Optional<RefreshToken> findByTokenHash(String tokenHash);

	// Bulk updates bypass the persistence context; flush pending changes first
	// and clear afterwards so already-loaded tokens are not read back stale.
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("update RefreshToken rt set rt.revoked = true where rt.user.id = :userId and rt.revoked = false")
	int revokeAllForUser(@Param("userId") Long userId);
}
