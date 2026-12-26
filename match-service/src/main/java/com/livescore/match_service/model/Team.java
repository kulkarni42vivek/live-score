package com.livescore.match_service.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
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
	private String id ;
	private String teamName;
	
	@OneToMany(mappedBy = "team", cascade = CascadeType.ALL)
	private List<Players> players = new ArrayList<>();
}
