package com.taskmanagement.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskmanagement.dto.ChangePasswordRequest;
import com.taskmanagement.dto.UpdateProfileRequest;
import com.taskmanagement.dto.UserResponse;
import com.taskmanagement.security.AppUserPrincipal;
import com.taskmanagement.service.ProfileService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

	private final ProfileService profileService;

	public ProfileController(ProfileService profileService) {
		this.profileService = profileService;
	}

	@PostMapping("/get")
	public UserResponse get(@AuthenticationPrincipal AppUserPrincipal principal) {
		return profileService.get(principal);
	}

	@PostMapping("/update")
	public UserResponse update(@Valid @RequestBody UpdateProfileRequest request,
			@AuthenticationPrincipal AppUserPrincipal principal) {
		return profileService.update(request, principal);
	}

	@PostMapping("/password")
	public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
			@AuthenticationPrincipal AppUserPrincipal principal) {
		profileService.changePassword(request, principal);
		return ResponseEntity.noContent().build();
	}
}
