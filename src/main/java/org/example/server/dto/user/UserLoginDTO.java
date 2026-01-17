package org.example.server.dto.user;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter @Setter
public class UserLoginDTO {
    @NotBlank(message = "UserLoginDTO: must have an identifier!")
    private String identifier;  // could be username or email

    @NotBlank(message = "UserLoginDTO: must have a password")
    private String password;

    private String deviceId;    // device id use in multi-device login management
    private String clientType;  // client type: WEB/IOS/ANDROID

}
