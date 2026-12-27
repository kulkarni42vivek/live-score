package com.livescore.match_service.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
@Table(name = "livescore_match_details", 
	uniqueConstraints = { @UniqueConstraint(columnNames = "match_date") }
)
@Getter
@Setter
@Builder
public class Match {

	@Id
	@GeneratedValue(
		strategy = GenerationType.SEQUENCE , 
		generator = "match_seq"
	)
	private int matchId;
	private String matchDescription;
	private String teamOne;
	private String teamTwo;
	private int overs;
	
	@Enumerated(EnumType.STRING)
	private MatchStatus matchStatus;
	
	private String matchWinner;
	private String matchWinningReason;
	private LocalDateTime matchDate;
	
	@CreationTimestamp
	private LocalDateTime createdOn;
	
	@UpdateTimestamp
	private LocalDateTime updatedOn;

}
