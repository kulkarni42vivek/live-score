package com.livescore.match_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.livescore.match_service.dtos.TeamDTO;
import com.livescore.match_service.dtos.TeamResponseDTO;
import com.livescore.match_service.service.TeamService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

	private final TeamService teamService;

	@PostMapping("createTeam")
	public ResponseEntity<TeamResponseDTO> createTeam(@RequestBody TeamDTO request) {
		TeamResponseDTO response = this.teamService.createTeam(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

	
	@GetMapping("getTeamDetails/{teamId}")
	public ResponseEntity<TeamDTO> getTeamDetails(@PathVariable String teamId) {
		return ResponseEntity.ok(this.teamService.getTeamDetails(teamId));
	}
}