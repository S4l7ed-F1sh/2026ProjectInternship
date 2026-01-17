package org.example.server.dto.user;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Getter @Setter
public class PasswordUpdateDTO {
    @NotBlank(message = "PasswordUpdateDTO: must have an token!")
    private String token;

    @NotBlank(message = "PasswordUpdateDTO: must have an old password!")
    private String oldPassword;

    @NotBlank(message = "PasswordUpdateDTO: must have a new password!")
    @Size(min = 6, max = 100, message = "PasswordUpdateDTO: wrong password length (6, 100)!")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d@$!%*#?&]{6,}$",
            message = "PasswordUpdateDTO: password must have letter and number!")
    private String newPassword;

    @NotBlank(message = "PasswordUpdateDTO: must have a confirm password!")
    private String confirmPassword;

    // verification method
    public boolean isPasswordMatch() {
        return newPassword != null && newPassword.equals(confirmPassword);
    }
}
