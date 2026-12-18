package com.chatop.dto.message;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;

public record MessageRequest(
        @JsonProperty("rental_id") Integer rentalId,

        @Schema(description = "Identifiant de la location", example = "3")
        @JsonProperty("user_id") Integer userId,

        @Schema(description = "Contenu du message", example = "Bonjour, le logement est-il disponible ?")
        String message) {
}
