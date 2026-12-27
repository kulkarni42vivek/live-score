package com.livescore.match_service.dtos;

import java.time.LocalDateTime;

import com.livescore.match_service.model.MatchStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;


@RequiredArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@Builder
public class MatchDTO {

	private String id ;
	private String matchDescription;
	private String teamOne;
	private String teamTwo ;
	private int overs;
	private MatchStatus matchStatus;
	private String matchWinner;
	private String matchWinningReason;
	private LocalDateTime matchDate;
}
