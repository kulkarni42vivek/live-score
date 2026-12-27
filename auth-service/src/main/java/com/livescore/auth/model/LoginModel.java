package com.livescore.auth.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;



@ToString
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "livescore_users")
@Builder
public class LoginModel {
	
	@Id
	@Column(unique = true,nullable = false , length = 200)
	private String email ;
	@Column(nullable = false)
	private String password ;
	@Column(nullable = false)
	private String role ;
}
