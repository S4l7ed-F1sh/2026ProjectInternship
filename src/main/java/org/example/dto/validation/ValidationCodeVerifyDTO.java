package org.example.dto.validation;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Builder
@Getter @Setter
public class ValidationCodeVerifyDTO {
    @NotBlank(message = "ValidationCodeVerifyDTO: must have a validation code type!")
    private String type;

    @NotBlank(message = "ValidationCodeVerifyDTO: must have a target!")
    private String target;

    @NotBlank(message = "ValidationCodeVerifyDTO: must have validation code!")
    @Size(min = 4, max = 6, message = "ValidationCodeVerifyDTO: illegal code length (4, 6)!")
    private String code;
}
