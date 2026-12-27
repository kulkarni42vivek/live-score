package com.livescore.match_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.livescore.match_service.dtos.MatchDTO;
import com.livescore.match_service.model.Match;
import com.livescore.match_service.service.MatchService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

	private final MatchService matchService;

	@PostMapping("createMatch")
	public ResponseEntity<Match> createMatch(@RequestBody MatchDTO request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(matchService.createMatch(request));
	}

	
	@GetMapping("getMatchById/{matchId}")
	public ResponseEntity<Match> getMatchById(@PathVariable Integer matchId) {

		return ResponseEntity.ok(matchService.getMatchById(matchId));
	}

	
	@GetMapping("/live")
	public ResponseEntity<List<Match>> getLiveMatches() {

		return ResponseEntity.ok(matchService.getLiveMatches());
	}

	@PutMapping("/{matchId}/status")
	public ResponseEntity<Match> updateMatchStatus(@PathVariable Integer matchId,
			@RequestBody MatchDTO request) {
		return ResponseEntity.ok(matchService.updateMatchStatus(matchId, request.getMatchStatus()));
	}
}