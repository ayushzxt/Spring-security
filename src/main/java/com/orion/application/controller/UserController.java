package com.orion.application.controller;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.orion.application.entity.UserAuthEntity;
import com.orion.application.service.UserAuthEntityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
public class UserController {

	@Autowired
	private UserAuthEntityService userAuthEntityService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@PostMapping("/auth/register")
	public ResponseEntity<String> register(@RequestBody UserAuthEntity userAuthDetails) {
		userAuthDetails.setPassword(passwordEncoder.encode(userAuthDetails.getPassword()));
		System.out.println(userAuthDetails.toString());
		userAuthEntityService.save(userAuthDetails);
		return ResponseEntity.ok("User registered successfully!");
	}
	
	@GetMapping("/path")
	public String getMethodName() {
		return new String("Hellow world");
	}
	

}
