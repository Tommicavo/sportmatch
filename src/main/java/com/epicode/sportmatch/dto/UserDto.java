package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.enums.RoleName;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UserDto(
		UUID id,
		String email,
		String name,
		String surname,
		String profileImageUrl,
		LocalDateTime registeredAt,
		List<RoleName> roles) {

	public static UserDto from(User user) {
		List<RoleName> roles = user.getUserRoles().stream()
				.map(userRole -> userRole.getRole().getName())
				.toList();
		return new UserDto(user.getId(), user.getEmail(), user.getName(), user.getSurname(),
				user.getProfileImageUrl(), user.getRegisteredAt(), roles);
	}
}
