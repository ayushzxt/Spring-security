package com.orion.application.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.orion.application.entity.UserAuthEntity;
import com.orion.application.repository.UserAuthEntityRepository;

@Service
public class UserAuthEntityService implements UserDetailsService {

	@Autowired
	private UserAuthEntityRepository userAuthEntityRepository;

	public UserDetails save(UserAuthEntity userAuth) {
		return userAuthEntityRepository.save(userAuth);
	}

	@Override
	public UserAuthEntity loadUserByUsername(String username) throws UsernameNotFoundException {

		return userAuthEntityRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("Usernot found"));
	}

}
