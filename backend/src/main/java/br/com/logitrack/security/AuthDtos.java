package br.com.logitrack.security;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record LoginRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 200) String password
    ) {
    }

    public record UserResponse(String email, String displayName) {
    }

    public record CsrfResponse(String token) {
    }

    public record LoginError(String message) {
    }
}

