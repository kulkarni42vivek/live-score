package com.livescore.match_service.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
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
@Entity(name = "match")
@Table(name="livescore_match_details")
@Getter
@Setter
@Builder
public class Match {

	@Id
	@GeneratedValue
	private String matchId ;
	private String matchDescription;
	private String teamOne;
	private String teamTwo ;
	private int overs;
	private String matchStatus;
	private String matchWinner;
	private String matchWinningReason;
	private LocalDateTime matchDate;
}
