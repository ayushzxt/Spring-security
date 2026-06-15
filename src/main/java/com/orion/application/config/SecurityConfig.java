package com.orion.application.config;


import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.orion.application.filter.JWTAuthenticationFilter;
import com.orion.application.filter.JWTRefreshFilter;
import com.orion.application.filter.JwtValidationFilter;
import com.orion.application.utility.JWTAuthenticationProvider;
import com.orion.application.utility.JWTUtil;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private final JWTUtil jwtUtil;
	private final UserDetailsService userDetailsService;

	public SecurityConfig(JWTUtil jwtUtil, UserDetailsService userDetailsService) {

		this.jwtUtil = jwtUtil;
		this.userDetailsService = userDetailsService;
	}

	@Bean
	public JWTAuthenticationProvider jwtAuthenticationProvider() {
		return new JWTAuthenticationProvider(jwtUtil, userDetailsService);
	}

	@Bean
	public DaoAuthenticationProvider daoAuthenticationProvider() {

		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);

//		provider.setUserDetailsService();
		provider.setPasswordEncoder(passwordEncoder());

		return provider;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager() {

		return new ProviderManager(List.of(daoAuthenticationProvider(), jwtAuthenticationProvider()));
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationManager authenticationManager)
			throws Exception {

		JWTAuthenticationFilter jwtAuthFilter = new JWTAuthenticationFilter(authenticationManager, jwtUtil);

		JwtValidationFilter jwtValidationFilter = new JwtValidationFilter(authenticationManager);

		JWTRefreshFilter jwtRefreshFilter = new JWTRefreshFilter(jwtUtil, authenticationManager);

		http.authorizeHttpRequests(
				auth -> auth.requestMatchers("/auth/register", "/generate-token", "/refresh-token").permitAll()
						.anyRequest().authenticated())
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.csrf(csrf -> csrf.disable()).addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
				.addFilterAfter(jwtValidationFilter, JWTAuthenticationFilter.class)
				.addFilterAfter(jwtRefreshFilter, JwtValidationFilter.class);

		return http.build();
	}
}