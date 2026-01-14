package org.example.dto.message;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Builder
@Getter @Setter
public class MessageReactionDTO {
    @NotBlank(message = "MessageReactionDTO: must have a message id")
    private String messageId;

    @NotBlank(message = "MessageReactionDTO: must have a user id")
    private String userId;

    @NotBlank(message = "MessageReactionDTO: must have a reaction type")
    private String reactionType; // 如："👍", "❤️", "😂"等

    private LocalDateTime timestamp;
}
