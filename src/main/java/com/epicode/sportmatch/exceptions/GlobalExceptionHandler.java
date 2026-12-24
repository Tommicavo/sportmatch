package com.epicode.sportmatch.exceptions;

import com.epicode.sportmatch.dto.ErrorDto;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(ApiException.class)
	public ResponseEntity<ErrorDto> handleApiException(ApiException ex, HttpServletRequest request) {
		return build(ex.getStatus(), ex.getMessage(), request);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorDto> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
		Map<String, String> errors = new LinkedHashMap<>();
		for (FieldError error : ex.getBindingResult().getFieldErrors()) {
			errors.putIfAbsent(error.getField(), error.getDefaultMessage());
		}
		return build(HttpStatus.BAD_REQUEST, "Some fields are not valid", request, errors);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ErrorDto> handleUnreadableBody(HttpMessageNotReadableException ex, HttpServletRequest request) {
		return build(HttpStatus.BAD_REQUEST, "The request body is missing or malformed", request);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorDto> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
		return build(HttpStatus.BAD_REQUEST, "Invalid value for parameter '" + ex.getName() + "'", request);
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ResponseEntity<ErrorDto> handleFileTooLarge(MaxUploadSizeExceededException ex, HttpServletRequest request) {
		return build(HttpStatus.valueOf(413), "The file is too large, the maximum is 5 MB", request);
	}

	@ExceptionHandler(MultipartException.class)
	public ResponseEntity<ErrorDto> handleMultipart(MultipartException ex, HttpServletRequest request) {
		return build(HttpStatus.BAD_REQUEST, "The request must be multipart/form-data with a file", request);
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ErrorDto> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
		return build(HttpStatus.UNAUTHORIZED, "Authentication failed", request);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ErrorDto> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
		return build(HttpStatus.FORBIDDEN, "You don't have permission to do this", request);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorDto> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
		log.warn("Database constraint violated on {}", request.getRequestURI(), ex);
		return build(HttpStatus.CONFLICT, "The operation conflicts with existing data", request);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorDto> handleGeneric(Exception ex, HttpServletRequest request) {
		if (ex instanceof ErrorResponse errorResponse) {
			HttpStatus status = HttpStatus.valueOf(errorResponse.getStatusCode().value());
			return build(status, errorResponse.getBody().getDetail(), request);
		}
		log.error("Unexpected error on {}", request.getRequestURI(), ex);
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong, please try again later", request);
	}

	private ResponseEntity<ErrorDto> build(HttpStatus status, String message, HttpServletRequest request) {
		return build(status, message, request, Map.of());
	}

	private ResponseEntity<ErrorDto> build(HttpStatus status, String message, HttpServletRequest request,
			Map<String, String> errors) {
		ErrorDto body = new ErrorDto(LocalDateTime.now(), status.value(), status.getReasonPhrase(), message,
				request.getRequestURI(), errors);
		return ResponseEntity.status(status).body(body);
	}
}
