package org.example.dto.message;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Builder
@Getter @Setter
public class MessageUpdateDTO {
    @NotBlank(message = "MessageUpdateDTO: must have a message id!")
    private String messageId;

    @NotBlank(message = "MessageUpdateDTO: must have an updater id!")
    private String updaterId;

    @Size(max = 5000, message = "MessageUpdateDTO: message content too long!")
    private String content;
}
