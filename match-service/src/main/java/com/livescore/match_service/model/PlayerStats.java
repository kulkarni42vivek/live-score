package com.livescore.match_service.model;

import java.math.BigInteger;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
@Entity
@Table(name="livescore_players_stats_details")
@Getter
@Setter
@Builder
public class PlayerStats {
	@Id
	@GeneratedValue(
		strategy = GenerationType.SEQUENCE , 
		generator = "player_stat_seq"
	)
	private int playerid ;
	private int wickets ;
	private int oversBowled ;
	private int totalScore;
	private int oversBatted;
	
}
