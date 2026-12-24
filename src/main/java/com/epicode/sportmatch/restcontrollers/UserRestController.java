package com.epicode.sportmatch.restcontrollers;

import com.epicode.sportmatch.dto.SaveLocationDto;
import com.epicode.sportmatch.dto.UpdateUserDto;
import com.epicode.sportmatch.dto.UserDto;
import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.services.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/users")
public class UserRestController {

	private final UserService userService;

	public UserRestController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/me")
	public ResponseEntity<UserDto> getMyProfile(@AuthenticationPrincipal User user) {
		return ResponseEntity.ok(userService.getProfile(user.getId()));
	}

	@PutMapping("/me")
	public ResponseEntity<UserDto> updateMyProfile(@AuthenticationPrincipal User user,
			@RequestBody @Validated UpdateUserDto dto) {
		return ResponseEntity.ok(userService.updateProfile(user.getId(), dto));
	}

	@PatchMapping("/me/profile-image")
	public ResponseEntity<UserDto> updateMyProfileImage(@AuthenticationPrincipal User user,
			@RequestParam("file") MultipartFile file) {
		return ResponseEntity.ok(userService.updateProfileImage(user.getId(), file));
	}

	@PutMapping("/me/location")
	public ResponseEntity<UserDto> updateMyLocation(@AuthenticationPrincipal User user,
			@RequestBody @Validated SaveLocationDto dto) {
		return ResponseEntity.ok(userService.updateLocation(user.getId(), dto));
	}
}
