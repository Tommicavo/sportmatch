package com.epicode.sportmatch.services;

import com.epicode.sportmatch.dto.SaveLocationDto;
import com.epicode.sportmatch.dto.UpdateUserDto;
import com.epicode.sportmatch.dto.UserDto;
import com.epicode.sportmatch.entities.Location;
import com.epicode.sportmatch.entities.PitchManager;
import com.epicode.sportmatch.entities.Player;
import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.exceptions.BadRequestException;
import com.epicode.sportmatch.exceptions.NotFoundException;
import com.epicode.sportmatch.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.util.UUID;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final LocationService locationService;

	public UserService(UserRepository userRepository, LocationService locationService) {
		this.userRepository = userRepository;
		this.locationService = locationService;
	}

	@Transactional(readOnly = true)
	public UserDto getProfile(UUID userId) {
		return UserDto.from(findUser(userId));
	}

	@Transactional
	public UserDto updateProfile(UUID userId, UpdateUserDto dto) {
		User user = findUser(userId);
		user.setName(dto.name());
		user.setSurname(dto.surname());

		if (user instanceof Player player) {
			player.setMotto(dto.motto());
			player.setDominantHand(dto.dominantHand());
			player.setDominantFoot(dto.dominantFoot());
		} else if (user instanceof PitchManager manager) {
			if (!StringUtils.hasText(dto.businessName()) || !StringUtils.hasText(dto.phone())) {
				throw new BadRequestException("Business name and phone are required for a manager");
			}
			manager.setBusinessName(dto.businessName());
			manager.setPhone(dto.phone());
		}
		return UserDto.from(user);
	}

	public UserDto updateLocation(UUID userId, SaveLocationDto dto) {
		Location location = locationService.findOrCreate(dto.city(), dto.address());
		User user = findUser(userId);
		user.setLocation(location);
		userRepository.save(user);
		return UserDto.from(user);
	}

	private User findUser(UUID userId) {
		return userRepository.findByIdWithRoles(userId)
				.orElseThrow(() -> new NotFoundException("User not found"));
	}
}
