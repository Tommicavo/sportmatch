package com.epicode.sportmatch.services;

import com.epicode.sportmatch.dto.LoginDto;
import com.epicode.sportmatch.dto.LoginResponseDto;
import com.epicode.sportmatch.dto.RegisterDto;
import com.epicode.sportmatch.dto.UserDto;
import com.epicode.sportmatch.entities.PitchManager;
import com.epicode.sportmatch.entities.Player;
import com.epicode.sportmatch.entities.Role;
import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.exceptions.BadRequestException;
import com.epicode.sportmatch.exceptions.ConflictException;
import com.epicode.sportmatch.exceptions.UnauthorizedException;
import com.epicode.sportmatch.repositories.RoleRepository;
import com.epicode.sportmatch.repositories.UserRepository;
import com.epicode.sportmatch.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthenticationService {

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;

	public AuthenticationService(UserRepository userRepository, RoleRepository roleRepository,
			PasswordEncoder passwordEncoder, JwtService jwtService) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
	}

	@Transactional
	public UserDto register(RegisterDto dto) {
		String email = normalizeEmail(dto.email());
		if (userRepository.existsByEmail(email)) {
			throw new ConflictException("This email is already registered");
		}

		User user = switch (dto.role()) {
			case PLAYER -> createPlayer(dto, email);
			case MANAGER -> createPitchManager(dto, email);
			case ADMIN -> throw new BadRequestException("You can only register as PLAYER or MANAGER");
		};

		Role role = roleRepository.findByName(dto.role())
				.orElseThrow(() -> new IllegalStateException("Role not found: " + dto.role()));
		user.addRole(role);
		return UserDto.from(userRepository.save(user));
	}

	@Transactional(readOnly = true)
	public LoginResponseDto login(LoginDto dto) {
		User user = userRepository.findByEmail(normalizeEmail(dto.email()))
				.filter(found -> passwordEncoder.matches(dto.password(), found.getPassword()))
				.orElseThrow(() -> new UnauthorizedException("Wrong email or password"));

		if (!user.isEnabled()) {
			throw new UnauthorizedException("This account is disabled");
		}
		return new LoginResponseDto(jwtService.generateToken(user));
	}

	private Player createPlayer(RegisterDto dto, String email) {
		return new Player(email, passwordEncoder.encode(dto.password()), dto.name(), dto.surname());
	}

	private PitchManager createPitchManager(RegisterDto dto, String email) {
		if (isBlank(dto.businessName()) || isBlank(dto.phone())) {
			throw new BadRequestException("Business name and phone are required to register as MANAGER");
		}
		return new PitchManager(email, passwordEncoder.encode(dto.password()), dto.name(), dto.surname(),
				dto.businessName(), dto.phone());
	}

	private String normalizeEmail(String email) {
		return email.trim().toLowerCase();
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
