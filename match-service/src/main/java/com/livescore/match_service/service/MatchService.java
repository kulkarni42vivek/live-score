package com.livescore.match_service.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.livescore.match_service.dtos.MatchDTO;
import com.livescore.match_service.exception.MatchCustomException;
import com.livescore.match_service.model.Match;
import com.livescore.match_service.repo.MatchRepo;

@Service
public class MatchService {

	private final MatchRepo repo;

	MatchService(MatchRepo repo) {
		this.repo = repo;
	}

	public Match createMatch(MatchDTO request) {

		if (this.repo.existsByMatchDateAndTeamOneAndTeamTwo(request.getMatchDate(), request.getTeamOne(),
				request.getTeamTwo())) {
			throw new MatchCustomException("Match already exists");
		}

		Match match = Match.builder().matchDescription(request.getMatchDescription()).teamOne(request.getTeamOne())
				.teamTwo(request.getTeamTwo()).overs(request.getOvers()).matchStatus("UPCOMING")
				.matchDate(request.getMatchDate()).build();

		return this.repo.save(match);
	}

	public Match getMatchById(String matchId) {
		return this.repo.findById(matchId).orElseThrow(() -> new RuntimeException("Match not found: " + matchId));
	}

	public List<Match> getLiveMatches() {
		return this.repo.findByMatchStatus("LIVE");
	}

	public Match updateMatchStatus(String matchId, String matchStatus) {
		Match match = getMatchById(matchId);
		match.setMatchStatus(matchStatus);
		return this.repo.save(match);
	}
}
