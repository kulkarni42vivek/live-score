package com.livescore.match_service.dtos;

import java.util.List;

public record TeamResponseDTO(
        String id,
        String teamName,
        List<PlayerResponseDTO> players
) {
}
