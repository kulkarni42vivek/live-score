package com.livescore.match_service.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.livescore.match_service.model.Match;

import java.time.LocalDateTime;

public interface MatchRepo extends JpaRepository<Match, Integer> {
	List<Match> findByMatchStatus(String matchStatus);
	boolean existsByMatchDateAndTeamOneAndTeamTwo(LocalDateTime matchDate, String teamOne, String teamTwo);
}
