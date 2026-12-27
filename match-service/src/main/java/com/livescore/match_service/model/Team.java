package com.livescore.match_service.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "Team")
@Table(name="livescore_team_details")
@Getter
@Setter
@Builder
public class Team {
	@Id
	@UuidGenerator
	@Column(nullable = false, updatable = false)
	private String id ;
	
	@Column(nullable = false , unique = true)
	private String teamName;
	
	@OneToMany(mappedBy = "team", cascade = CascadeType.ALL)
	private List<Players> players = new ArrayList<>();
	
	@CreationTimestamp
	private LocalDateTime createdOn;
	
	@UpdateTimestamp
	private LocalDateTime updatedOn;
}
