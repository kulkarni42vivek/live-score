package com.livescore.match_service.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.livescore.match_service.dtos.MatchDTO;
import com.livescore.match_service.exception.MatchCustomException;
import com.livescore.match_service.model.Match;
import com.livescore.match_service.model.MatchStatus;
import com.livescore.match_service.repo.MatchRepo;

import jakarta.transaction.Transactional;

@Service
public class MatchService {

	private final MatchRepo repo;

	MatchService(MatchRepo repo) {
		this.repo = repo;
	}

	@Transactional
	public Match createMatch(MatchDTO request) {

		if (this.repo.existsByMatchDateAndTeamOneAndTeamTwo(request.getMatchDate(), request.getTeamOne(),
				request.getTeamTwo())) {
			throw new MatchCustomException("Match already exists");
		}

		Match match = Match.builder().matchDescription(request.getMatchDescription()).teamOne(request.getTeamOne())
				.teamTwo(request.getTeamTwo()).overs(request.getOvers()).matchStatus(MatchStatus.UPCOMING)
				.matchDate(request.getMatchDate()).build();
		
		return this.repo.save(match);
	}

	public Match getMatchById(Integer matchId) {
		return this.repo.findById(matchId).orElseThrow(() -> new RuntimeException("Match not found: " + matchId));
	}

	public List<Match> getLiveMatches() {
		return this.repo.findByMatchStatus("LIVE");
	}

	@Transactional
	public Match updateMatchStatus(Integer matchId, MatchStatus matchStatus) {
		Match match = getMatchById(matchId);
		match.setMatchStatus(matchStatus);
		return this.repo.save(match);
	}
}
