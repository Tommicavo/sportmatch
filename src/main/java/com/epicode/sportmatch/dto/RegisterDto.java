package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.enums.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterDto(
		@NotBlank(message = "Email is required")
		@Email(message = "Email is not valid")
		@Size(max = 255, message = "Email is too long")
		String email,

		@NotBlank(message = "Password is required")
		@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^\\p{L}\\p{N}\\s]).{8,72}$",
				message = "Password must have 8 to 72 characters, with at least one lowercase letter, one uppercase letter, one number and one symbol")
		String password,

		@NotBlank(message = "Name is required")
		@Size(max = 50, message = "Name can have at most 50 characters")
		String name,

		@NotBlank(message = "Surname is required")
		@Size(max = 50, message = "Surname can have at most 50 characters")
		String surname,

		@NotNull(message = "Role is required: PLAYER or MANAGER")
		RoleName role,

		@Size(max = 100, message = "Business name can have at most 100 characters")
		String businessName,

		@Size(max = 20, message = "Phone can have at most 20 characters")
		String phone) {
}
