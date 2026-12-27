package com.livescore.match_service.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.livescore.match_service.dtos.PlayersDTO;
import com.livescore.match_service.dtos.TeamDTO;
import com.livescore.match_service.dtos.PlayerResponseDTO;
import com.livescore.match_service.dtos.TeamResponseDTO;
import com.livescore.match_service.model.Players;
import com.livescore.match_service.model.Team;
import com.livescore.match_service.repo.TeamRepo;

import jakarta.transaction.Transactional;

@Service
public class TeamService {
	
	
	private final TeamRepo teamrepo;
	
	TeamService(TeamRepo teamrepo){
		this.teamrepo = teamrepo;
	}

	
	public TeamDTO getTeamDetails(String teamId) {
		Optional<Team> team = teamrepo.findById(teamId);
		if(team.isPresent()) {
			List<PlayersDTO> list = team.get().getPlayers().stream()
					.map(obj-> PlayersDTO.builder()
						.playerName(obj.getPlayerName())
						.playerid(obj.getPlayerid())
						.Team(obj.getTeam() == null ? null : obj.getTeam().getId())
						.build())
					.toList();
			
			return TeamDTO.builder()
				.playersList(list)
				.teamName(team.get().getTeamName())
				.build();
		}
		else {
			return null;
		}
	}

	@Transactional
	public TeamResponseDTO createTeam(TeamDTO request) {
		List<Players> playersList = request.getPlayersList() == null
				? new ArrayList<>()
				: request.getPlayersList()
				.stream()
				.map(obj -> Players.builder()
						.playerName(obj.getPlayerName())
						.build()
				)
				.collect(java.util.stream.Collectors.toCollection(ArrayList::new));
		Team team = Team.builder()
			.teamName(request.getTeamName())
			.players(new ArrayList<>(playersList))
			.build();
		playersList.forEach(player -> player.setTeam(team));
		Team savedTeam = this.teamrepo.save(team);

		List<PlayerResponseDTO> playerResponses = savedTeam.getPlayers().stream()
				.map(player -> new PlayerResponseDTO(player.getPlayerid(), player.getPlayerName()))
				.toList();

		return new TeamResponseDTO(savedTeam.getId(), savedTeam.getTeamName(), playerResponses);
	}
}
