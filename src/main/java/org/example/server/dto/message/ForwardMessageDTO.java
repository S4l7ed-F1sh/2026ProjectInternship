package org.example.server.dto.message;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

@Builder
@Getter @Setter
public class ForwardMessageDTO {
    @NotBlank(message = "ForwardMessageDTO: must have a message id!")
    private String messageId;

    @NotBlank(message = "ForwardMessageDTO: must have a operator id!")
    private String operatorId;

    @NotEmpty(message = "ForwardMessageDTO: chat id list can't be empty!")
    private List<String> targetChatIds;

    private String comment;
    private boolean asQuote;

}
