package com.taskmanagement.service;

import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskmanagement.dto.CreateUserRequest;
import com.taskmanagement.dto.UpdateUserRequest;
import com.taskmanagement.dto.UserResponse;
import com.taskmanagement.entity.ActivityAction;
import com.taskmanagement.entity.Role;
import com.taskmanagement.entity.User;
import com.taskmanagement.exception.BusinessRuleException;
import com.taskmanagement.exception.DuplicateResourceException;
import com.taskmanagement.exception.ResourceNotFoundException;
import com.taskmanagement.repository.UserRepository;
import com.taskmanagement.security.AppUserPrincipal;

/**
 * Deleting a user is a soft delete: the account is deactivated and its
 * refresh tokens revoked, so task and audit history stay intact.
 */
@Service
public class UserService {

	private final UserRepository userRepository;
	private final RefreshTokenService refreshTokenService;
	private final PasswordEncoder passwordEncoder;
	private final ApplicationEventPublisher eventPublisher;

	public UserService(UserRepository userRepository, RefreshTokenService refreshTokenService,
			PasswordEncoder passwordEncoder, ApplicationEventPublisher eventPublisher) {
		this.userRepository = userRepository;
		this.refreshTokenService = refreshTokenService;
		this.passwordEncoder = passwordEncoder;
		this.eventPublisher = eventPublisher;
	}

	@Transactional(readOnly = true)
	public List<UserResponse> list(String search, Role role, Boolean active) {
		String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();
		return userRepository.search(normalizedSearch, role, active).stream().map(UserResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public List<UserResponse> listActive() {
		return userRepository.findByActiveTrueOrderByNameAsc().stream().map(UserResponse::from).toList();
	}

	@Transactional(readOnly = true)
	public UserResponse get(Long id) {
		return UserResponse.from(requireUser(id));
	}

	@Transactional
	public UserResponse create(CreateUserRequest request, AppUserPrincipal actor) {
		if (userRepository.existsByUsername(request.username())) {
			throw new DuplicateResourceException("Username is already taken");
		}
		if (userRepository.existsByEmail(request.email())) {
			throw new DuplicateResourceException("Email is already in use");
		}

		User user = new User();
		user.setUsername(request.username());
		user.setName(request.name());
		user.setEmail(request.email());
		user.setPassword(passwordEncoder.encode(request.password()));
		user.setRole(request.role());
		user.setActive(request.active());
		userRepository.save(user);

		eventPublisher.publishEvent(new ActivityEvent(actor.getId(), ActivityAction.USER_CREATED,
				"Created user %s (%s)".formatted(user.getUsername(), user.getRole())));
		return UserResponse.from(user);
	}

	@Transactional
	public UserResponse update(Long id, UpdateUserRequest request, AppUserPrincipal actor) {
		User user = requireUser(id);
		if (userRepository.existsByEmailAndIdNot(request.email(), id)) {
			throw new DuplicateResourceException("Email is already in use");
		}
		if (id.equals(actor.getId()) && !request.active()) {
			throw new BusinessRuleException("You cannot deactivate your own account");
		}

		boolean deactivated = user.isActive() && !request.active();
		user.setName(request.name());
		user.setEmail(request.email());
		user.setRole(request.role());
		user.setActive(request.active());
		if (deactivated) {
			refreshTokenService.revokeAllForUser(user.getId());
		}

		eventPublisher.publishEvent(new ActivityEvent(actor.getId(), ActivityAction.USER_UPDATED,
				"Updated user %s".formatted(user.getUsername())));
		return UserResponse.from(user);
	}

	@Transactional
	public void deactivate(Long id, AppUserPrincipal actor) {
		User user = requireUser(id);
		if (id.equals(actor.getId())) {
			throw new BusinessRuleException("You cannot deactivate your own account");
		}

		user.setActive(false);
		refreshTokenService.revokeAllForUser(user.getId());
		eventPublisher.publishEvent(new ActivityEvent(actor.getId(), ActivityAction.USER_DEACTIVATED,
				"Deactivated user %s".formatted(user.getUsername())));
	}

	private User requireUser(Long id) {
		return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
	}
}
