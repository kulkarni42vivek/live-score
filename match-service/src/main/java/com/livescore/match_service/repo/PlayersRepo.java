package com.livescore.match_service.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.livescore.match_service.model.Players;

public interface PlayersRepo extends JpaRepository<Players, Integer> {

}
