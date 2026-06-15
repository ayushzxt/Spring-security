package com.orion.application.filter;

import java.io.IOException;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.web.filter.OncePerRequestFilter;

import com.orion.application.utility.JWTUtil;
import com.orion.application.utility.JwtAuthenticationToken;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JWTRefreshFilter extends OncePerRequestFilter {

	private final AuthenticationManager authenticationManager;
	private final JWTUtil jwtUtil;

	public JWTRefreshFilter(JWTUtil jwtUtil, AuthenticationManager authenticationManager) {

		this.jwtUtil = jwtUtil;
		this.authenticationManager = authenticationManager;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {

		if (!request.getServletPath().equals("/refresh-token")) {
			filterChain.doFilter(request, response);
			return;
		}

		String refreshToken = extractJwtFromRequest(request);

		if (refreshToken == null) {
			response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
			response.getWriter().write("Refresh token not found");
			return;
		}

		JwtAuthenticationToken authenticationToken = new JwtAuthenticationToken(refreshToken);

		Authentication authResult = authenticationManager.authenticate(authenticationToken);

		if (authResult.isAuthenticated()) {

			String newToken = jwtUtil.generateToken(authResult.getName(), 15); // 15 minutes

			response.setHeader("Authorization", "Bearer " + newToken);

			response.setContentType("application/json");

			response.getWriter().write("{\"accessToken\":\"" + newToken + "\"}");
		}
	}

	private String extractJwtFromRequest(HttpServletRequest request) {

		Cookie[] cookies = request.getCookies();

		if (cookies == null) {
			return null;
		}

		for (Cookie cookie : cookies) {

			if ("refreshToken".equals(cookie.getName())) {
				return cookie.getValue();
			}
		}

		return null;
	}
}
