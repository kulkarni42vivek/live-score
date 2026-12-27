package com.livescore.auth.security;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.livescore.auth.model.LoginModel;
import com.livescore.auth.repo.LoginRepo;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final LoginRepo loginRepo;

	public CustomUserDetailsService(LoginRepo loginRepo) {
		this.loginRepo = loginRepo;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

		LoginModel loginModel = this.loginRepo.findByEmail(username).size() == 1
				? this.loginRepo.findByEmail(username).get(0)
				: null;
		if (loginModel == null) {
			throw new UsernameNotFoundException("User not found");
		}

		String[] roles = loginModel.getRole().split(",");

		List<SimpleGrantedAuthority> glist = List.of(roles).stream().map(SimpleGrantedAuthority::new)
				.collect(Collectors.toList());

		UserDetailsModel response = UserDetailsModel.builder().username(loginModel.getEmail())
				.password(loginModel.getPassword()).authorities(glist).build();

		return response;

	}

}
