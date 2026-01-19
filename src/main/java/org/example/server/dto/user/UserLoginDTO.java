package org.example.server.dto.user;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter @Setter
public class UserLoginDTO {

    @NotBlank(message = "UserLoginDTO: must have an identifier!")
    private String identifier;

    @NotBlank(message = "UserLoginDTO: must have a password")
    private String password;

    public UserLoginDTO() {}
}
