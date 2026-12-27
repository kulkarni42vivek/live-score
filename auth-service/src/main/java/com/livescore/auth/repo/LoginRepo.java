package com.livescore.auth.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.livescore.auth.model.LoginModel;
import java.util.List;


public interface LoginRepo extends JpaRepository<LoginModel, String> {
	public boolean existsByEmail(String email);
	public List<LoginModel> findByEmail(String email);
}
