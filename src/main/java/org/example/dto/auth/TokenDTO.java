package org.example.dto.auth;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class TokenDTO {
    private String accessToken;
    private String refreshToken;
    private long accessTokenExpiresIn;
    private long refreshTokenExpiresIn;
}
