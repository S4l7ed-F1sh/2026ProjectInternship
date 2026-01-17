package org.example.server.dto.user;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.Map;

@Getter @Setter
public class UserProfileUpdateDTO {
    @Size(min = 3, max = 50, message = "UserProfileUpdateDTO: wrong username length!")
    private String username;

    @Email(message = "UserProfileUpdateDTO: wrong email format!")
    private String email;

    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "UserProfileUpdateDTO: wrong phone number format")
    private String phone;

    private String avatar;

//    private Map<String, String> customFields;

}
