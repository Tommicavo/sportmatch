package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.entities.PitchManager;
import com.epicode.sportmatch.entities.Player;
import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.enums.DominantSide;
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
		List<RoleName> roles,
		LocationDto location,
		String motto,
		DominantSide dominantHand,
		DominantSide dominantFoot,
		Integer rankingPoints,
		String businessName,
		String phone) {

	public static UserDto from(User user) {
		List<RoleName> roles = user.getUserRoles().stream()
				.map(userRole -> userRole.getRole().getName())
				.toList();
		Player player = user instanceof Player p ? p : null;
		PitchManager manager = user instanceof PitchManager m ? m : null;

		return new UserDto(
				user.getId(),
				user.getEmail(),
				user.getName(),
				user.getSurname(),
				user.getProfileImageUrl(),
				user.getRegisteredAt(),
				roles,
				user.getLocation() != null ? LocationDto.from(user.getLocation()) : null,
				player != null ? player.getMotto() : null,
				player != null ? player.getDominantHand() : null,
				player != null ? player.getDominantFoot() : null,
				player != null ? player.getRankingPoints() : null,
				manager != null ? manager.getBusinessName() : null,
				manager != null ? manager.getPhone() : null);
	}
}
