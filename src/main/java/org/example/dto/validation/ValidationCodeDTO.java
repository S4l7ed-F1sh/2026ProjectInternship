package org.example.dto.validation;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Builder
@Getter @Setter
public class ValidationCodeDTO {
    @NotBlank(message = "ValidationCodeDTO: must have a validation code type!")
    private String type; // REGISTER/LOGIN/RESET_PASSWORD

    @NotBlank(message = "ValidationCodeDTO: must have a target!")
    private String target; // EMAIL/PHONE_NUMBER

    private String channel; // EMAIL/SMS
}
