package com.epicode.sportmatch.security;

import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.exceptions.UnauthorizedException;
import com.epicode.sportmatch.repositories.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;
import java.io.IOException;
import java.util.UUID;

@Component
public class JwtFilter extends OncePerRequestFilter {

	private static final String BEARER = "Bearer ";

	private final JwtService jwtService;
	private final UserRepository userRepository;
	private final HandlerExceptionResolver exceptionResolver;

	public JwtFilter(JwtService jwtService, UserRepository userRepository,
			@Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
		this.jwtService = jwtService;
		this.userRepository = userRepository;
		this.exceptionResolver = exceptionResolver;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		try {
			authenticate(request);
		} catch (Exception ex) {
			exceptionResolver.resolveException(request, response, null, ex);
			return;
		}
		filterChain.doFilter(request, response);
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return new AntPathMatcher().match("/auth/**", request.getServletPath());
	}

	private void authenticate(HttpServletRequest request) {
		String header = request.getHeader("Authorization");
		if (header == null || !header.startsWith(BEARER)) {
			throw new UnauthorizedException("Provide a token in the Authorization header using the Bearer scheme");
		}

		UUID userId = jwtService.extractUserId(header.substring(BEARER.length()));
		User user = userRepository.findByIdWithRoles(userId)
				.filter(User::isEnabled)
				.orElseThrow(() -> new UnauthorizedException("This account doesn't exist or is disabled"));

		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
	}
}
