package com.livescore.auth.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.livescore.auth.exception.UserInformationNotFoundException;
import com.livescore.auth.model.ApiResponse;
import com.livescore.auth.model.LoginModel;
import com.livescore.auth.repo.LoginRepo;

@Service
public class LoginService {

	private final LoginRepo loginRepo;
	private final PasswordEncoder passwordEncoder;
	
	public LoginService(LoginRepo loginRepo ,PasswordEncoder passwordEncoder ) {
		this.loginRepo = loginRepo;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public ApiResponse<LoginModel> registerUser(LoginModel loginmodel) {

		boolean isEmailAlreadyPresent = this.loginRepo.existsByEmail(loginmodel.getEmail());

		if (isEmailAlreadyPresent) {
			loginmodel.setPassword(null);
			return ApiResponse.<LoginModel>builder()
					.data(loginmodel).errorCode("Test")
					.errorMessage("User Already Exists")
					.build();
		} else {
			String encodedPassword = this.passwordEncoder.encode(loginmodel.getPassword());
			LoginModel loginObj = LoginModel.builder()
					.email(loginmodel.getEmail())
					.password(encodedPassword)
					.role(loginmodel.getRole())
					.build();
			LoginModel saved = this.loginRepo.saveAndFlush(loginObj);
			
			LoginModel responseData = LoginModel.builder()
		            .email(saved.getEmail())
		            .role(saved.getRole())
		            .password(null)
		            .build();

			return ApiResponse.<LoginModel>builder().data(responseData).errorCode("Test")
					.errorMessage("User added successfully").build();
		}
	}

	public ApiResponse<LoginModel> getUserInformation(String email) {
		LoginModel response = null;
		List<LoginModel> emailList = this.loginRepo.findByEmail(email);

		if (emailList.size() == 1) {
			response = emailList.get(0);
		} else {
			throw new UserInformationNotFoundException("User not found with username: " + email);
		}
		return ApiResponse.<LoginModel>builder().data(response).errorCode(null)
				.errorMessage("User information fetched successfully").build();
	}
}
