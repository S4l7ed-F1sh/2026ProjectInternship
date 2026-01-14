package org.example.dto.auth;

import lombok.Getter;
import lombok.Setter;
import org.example.dto.user.UserDTO;

import java.time.LocalDateTime;

@Getter @Setter
public class LoginResultDTO {
    private String userId;
    private String username;
    private String accessToken;
    private String refreshToken;
    private LocalDateTime accessTokenExpiry;
    private LocalDateTime refreshTokenExpiry;
    private UserDTO userInfo;
}
