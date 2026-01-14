package org.example.dto.user;

import lombok.Getter;
import lombok.Setter;
import org.example.domain.User;

import javax.validation.constraints.NotNull;
import java.time.Duration;

@Getter @Setter
public class UserStatusUpdateDTO {
    @NotNull(message = "UserStatusUpdateDTO: must have a user status!")
    private User.UserStatus status;

//    private String customStatus;  // like "In meeting"/"Working"
//    private String statusMessage;
//    private Duration autoChangeDuration;
}
