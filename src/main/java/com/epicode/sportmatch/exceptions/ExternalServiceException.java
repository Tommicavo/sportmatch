package com.epicode.sportmatch.exceptions;

import org.springframework.http.HttpStatus;

public class ExternalServiceException extends ApiException {

	public ExternalServiceException(String message) {
		super(HttpStatus.BAD_GATEWAY, message);
	}
}
