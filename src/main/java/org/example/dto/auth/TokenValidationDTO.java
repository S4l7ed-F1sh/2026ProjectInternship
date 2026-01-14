package org.example.dto.auth;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter
public class TokenValidationDTO {
    private boolean valid;
    private String userId;
    private LocalDateTime issuedAt;
    private LocalDateTime expiresAt;
    private List<String> authorities;
    private String error;
}
