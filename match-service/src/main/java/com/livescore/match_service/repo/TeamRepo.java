package com.livescore.match_service.repo;


import org.springframework.data.jpa.repository.JpaRepository;

import com.livescore.match_service.model.Team;

public interface TeamRepo  extends JpaRepository<Team, String> {

}
