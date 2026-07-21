package com.taskmanagement.service;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.dto.ChangePasswordRequest;
import com.taskmanagement.dto.UpdateProfileRequest;
import com.taskmanagement.dto.UserResponse;
import com.taskmanagement.entity.ActivityAction;
import com.taskmanagement.entity.User;
import com.taskmanagement.exception.BusinessRuleException;
import com.taskmanagement.exception.DuplicateResourceException;
import com.taskmanagement.exception.ResourceNotFoundException;
import com.taskmanagement.repository.UserRepository;
import com.taskmanagement.security.AppUserPrincipal;

/**
 * Self-service profile updates. Role and status are deliberately not
 * editable here.
 */
@Service
public class ProfileService {

	private final UserRepository userRepository;
	private final RefreshTokenService refreshTokenService;
	private final PasswordEncoder passwordEncoder;
	private final ApplicationEventPublisher eventPublisher;

	public ProfileService(UserRepository userRepository, RefreshTokenService refreshTokenService,
			PasswordEncoder passwordEncoder, ApplicationEventPublisher eventPublisher) {
		this.userRepository = userRepository;
		this.refreshTokenService = refreshTokenService;
		this.passwordEncoder = passwordEncoder;
		this.eventPublisher = eventPublisher;
	}

	@Transactional(readOnly = true)
	public UserResponse get(AppUserPrincipal principal) {
		return UserResponse.from(requireUser(principal.getId()));
	}

	@Transactional
	public UserResponse update(UpdateProfileRequest request, AppUserPrincipal principal) {
		User user = requireUser(principal.getId());
		if (userRepository.existsByEmailAndIdNot(request.email(), user.getId())) {
			throw new DuplicateResourceException("Email is already in use");
		}

		user.setName(request.name());
		user.setEmail(request.email());
		eventPublisher.publishEvent(new ActivityEvent(user.getId(), ActivityAction.USER_UPDATED,
				"User %s updated their profile".formatted(user.getUsername())));
		return UserResponse.from(user);
	}

	@Transactional
	public void changePassword(ChangePasswordRequest request, AppUserPrincipal principal) {
		User user = requireUser(principal.getId());
		if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
			throw new BusinessRuleException("Current password is incorrect");
		}

		user.setPassword(passwordEncoder.encode(request.newPassword()));
		// Force re-login everywhere else: a changed password invalidates sessions.
		refreshTokenService.revokeAllForUser(user.getId());
		eventPublisher.publishEvent(new ActivityEvent(user.getId(), ActivityAction.USER_UPDATED,
				"User %s changed their password".formatted(user.getUsername())));
	}

	private User requireUser(Long id) {
		return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
	}
}
