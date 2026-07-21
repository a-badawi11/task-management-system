package com.taskmanagement.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.entity.RefreshToken;
import com.taskmanagement.entity.User;
import com.taskmanagement.exception.InvalidRefreshTokenException;
import com.taskmanagement.repository.RefreshTokenRepository;
import com.taskmanagement.security.JwtProperties;

/**
 * Refresh tokens are opaque random values, stored as SHA-256 hashes and
 * rotated on every use.
 */
@Service
public class RefreshTokenService {

	private static final SecureRandom RANDOM = new SecureRandom();

	private final RefreshTokenRepository refreshTokenRepository;
	private final JwtProperties jwtProperties;

	public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, JwtProperties jwtProperties) {
		this.refreshTokenRepository = refreshTokenRepository;
		this.jwtProperties = jwtProperties;
	}

	@Transactional
	public String issue(User user) {
		byte[] bytes = new byte[32];
		RANDOM.nextBytes(bytes);
		String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

		RefreshToken token = new RefreshToken();
		token.setUser(user);
		token.setTokenHash(sha256Hex(rawToken));
		token.setExpiresAt(LocalDateTime.now().plus(jwtProperties.refreshExpiration()));
		refreshTokenRepository.save(token);
		return rawToken;
	}

	/**
	 * Validates the raw token and revokes it (rotation). Returns the stored
	 * token so the caller can issue a replacement for the same user.
	 */
	@Transactional
	public RefreshToken consume(String rawToken) {
		RefreshToken token = refreshTokenRepository.findByTokenHash(sha256Hex(rawToken))
				.orElseThrow(InvalidRefreshTokenException::new);
		if (token.isRevoked() || token.getExpiresAt().isBefore(LocalDateTime.now()) || !token.getUser().isActive()) {
			throw new InvalidRefreshTokenException();
		}
		token.setRevoked(true);
		return token;
	}

	/** Revokes the given token if it belongs to the user. Idempotent. */
	@Transactional
	public void revokeIfOwnedBy(String rawToken, Long userId) {
		refreshTokenRepository.findByTokenHash(sha256Hex(rawToken))
				.filter(token -> token.getUser().getId().equals(userId))
				.ifPresent(token -> token.setRevoked(true));
	}

	@Transactional
	public void revokeAllForUser(Long userId) {
		refreshTokenRepository.revokeAllForUser(userId);
	}

	private static String sha256Hex(String value) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("SHA-256 not available", ex);
		}
	}
}
