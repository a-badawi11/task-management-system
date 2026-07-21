package com.taskmanagement.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.dto.AuthResponse;
import com.taskmanagement.dto.LoginRequest;
import com.taskmanagement.dto.RefreshTokenRequest;
import com.taskmanagement.dto.UserResponse;
import com.taskmanagement.entity.ActivityAction;
import com.taskmanagement.entity.RefreshToken;
import com.taskmanagement.entity.User;
import com.taskmanagement.repository.UserRepository;
import com.taskmanagement.security.AppUserPrincipal;
import com.taskmanagement.security.JwtService;

@Service
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final JwtService jwtService;
	private final RefreshTokenService refreshTokenService;
	private final ApplicationEventPublisher eventPublisher;

	public AuthService(AuthenticationManager authenticationManager, UserRepository userRepository,
			JwtService jwtService, RefreshTokenService refreshTokenService,
			ApplicationEventPublisher eventPublisher) {
		this.authenticationManager = authenticationManager;
		this.userRepository = userRepository;
		this.jwtService = jwtService;
		this.refreshTokenService = refreshTokenService;
		this.eventPublisher = eventPublisher;
	}

	@Transactional
	public AuthResponse login(LoginRequest request) {
		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
		AppUserPrincipal principal = (AppUserPrincipal) authentication.getPrincipal();
		User user = userRepository.findById(principal.getId()).orElseThrow();

		eventPublisher.publishEvent(new ActivityEvent(user.getId(), ActivityAction.LOGIN,
				"User %s logged in".formatted(user.getUsername())));
		return buildAuthResponse(user);
	}

	@Transactional
	public AuthResponse refresh(RefreshTokenRequest request) {
		RefreshToken consumed = refreshTokenService.consume(request.refreshToken());
		return buildAuthResponse(consumed.getUser());
	}

	@Transactional
	public void logout(RefreshTokenRequest request, AppUserPrincipal principal) {
		refreshTokenService.revokeIfOwnedBy(request.refreshToken(), principal.getId());
		eventPublisher.publishEvent(new ActivityEvent(principal.getId(), ActivityAction.LOGOUT,
				"User %s logged out".formatted(principal.getUsername())));
	}

	private AuthResponse buildAuthResponse(User user) {
		return new AuthResponse(jwtService.generateAccessToken(user), refreshTokenService.issue(user),
				UserResponse.from(user));
	}
}
