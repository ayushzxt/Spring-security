package com.orion.application.filter;

import java.io.IOException;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.filter.OncePerRequestFilter;

import com.orion.application.dto.LoginRequest;
import com.orion.application.utility.JWTUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

public class JWTAuthenticationFilter extends OncePerRequestFilter {

	private final AuthenticationManager authenticationManager;
	private final JWTUtil jwtUtil;

	public JWTAuthenticationFilter(AuthenticationManager authenticationManager, JWTUtil jwtUtil) {
		this.authenticationManager = authenticationManager;
		this.jwtUtil = jwtUtil;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		if (!request.getServletPath().equals("/generate-token")) {
			filterChain.doFilter(request, response);
			return;
		}

		ObjectMapper objectMapper = new ObjectMapper();

		LoginRequest loginRequest = objectMapper.readValue(request.getInputStream(), LoginRequest.class);

		UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
				loginRequest.getUsername(), loginRequest.getPassword());

		Authentication authResult = authenticationManager.authenticate(authToken);

		if (authResult.isAuthenticated()) {

			// Access Token (15 min)
			String token = jwtUtil.generateToken(authResult.getName(), 15);

			response.setHeader("Authorization", "Bearer " + token);

			// Refresh Token (7 days)
			String refreshToken = jwtUtil.generateToken(authResult.getName(), 7 * 24 * 60);

			Cookie refreshCookie = new Cookie("refreshToken", refreshToken);

			refreshCookie.setHttpOnly(true);

			// For local testing use false
			refreshCookie.setSecure(false);

			refreshCookie.setPath("/refresh-token");

			refreshCookie.setMaxAge(7 * 24 * 60 * 60);

			response.addCookie(refreshCookie);

			response.setContentType("application/json");

			response.getWriter().write("{\"accessToken\":\"" + token + "\"}");
		}
	}
}