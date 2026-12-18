package com.chatop.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Identifiants nécessaires à la connexion")
public class LoginRequest {

    @Schema(description = "Adresse e-mail du compte", example = "jean@example.com")
    private String email;

    @Schema(description = "Mot de passe du compte", example = "MotDePasse123!")
    private String password;

    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

}
