package com.epicode.sportmatch.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorDto(
		LocalDateTime timestamp,
		int status,
		String error,
		String message,
		String path,
		Map<String, String> errors) {
}
