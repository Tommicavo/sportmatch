package com.epicode.sportmatch.restcontrollers;

import com.epicode.sportmatch.dto.LoginDto;
import com.epicode.sportmatch.dto.LoginResponseDto;
import com.epicode.sportmatch.dto.RegisterDto;
import com.epicode.sportmatch.dto.UserDto;
import com.epicode.sportmatch.services.AuthenticationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationRestController {

	private final AuthenticationService authenticationService;

	public AuthenticationRestController(AuthenticationService authenticationService) {
		this.authenticationService = authenticationService;
	}

	@PostMapping("/register")
	public ResponseEntity<UserDto> register(@RequestBody @Validated RegisterDto dto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(authenticationService.register(dto));
	}

	@PostMapping("/login")
	public ResponseEntity<LoginResponseDto> login(@RequestBody @Validated LoginDto dto) {
		return ResponseEntity.ok(authenticationService.login(dto));
	}
}
