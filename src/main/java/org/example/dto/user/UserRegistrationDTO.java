package org.example.dto.user;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

public class UserRegistrationDTO {
    @NotBlank(message = "UserRegistrationDTO: must have a username!")
    @Size(min = 3, max = 50, message = "UserRegistrationDTO: wrong username length!")
    private String username;

    @Email(message = "UserRegistrationDTO: wrong format of email")
    private String email;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "UserRegistrationDTO wrong phone number format!")
    private String phone;

    @NotBlank(message = "UserRegistrationDTO: must have a password")
    @Size(min = 6, max = 100, message = "UserRegistrationDTO: wrog password length!")
    private String password;

    private String avatar;

    private String verificationCode;
}
