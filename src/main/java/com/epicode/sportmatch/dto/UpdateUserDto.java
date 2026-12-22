package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.enums.DominantSide;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserDto(
		@NotBlank(message = "Name is required")
		@Size(max = 50, message = "Name can have at most 50 characters")
		String name,

		@NotBlank(message = "Surname is required")
		@Size(max = 50, message = "Surname can have at most 50 characters")
		String surname,

		@Size(max = 150, message = "Motto can have at most 150 characters")
		String motto,

		DominantSide dominantHand,

		DominantSide dominantFoot,

		@Size(max = 100, message = "Business name can have at most 100 characters")
		String businessName,

		@Size(max = 20, message = "Phone can have at most 20 characters")
		String phone) {
}
