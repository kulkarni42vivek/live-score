package com.livescore.match_service.model;

import org.hibernate.annotations.UuidGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Entity(name = "players")
@Table(name="livescore_players_details")
@Getter
@Setter
@Builder
public class Players {
	@Id
	@UuidGenerator
	@Column(nullable = false, updatable = false)
	private String playerid ;
	
	@Column(nullable = false)
	private String playerName;
	
	@ManyToOne
	@JoinColumn(name = "team_id")
	private Team team;
}
