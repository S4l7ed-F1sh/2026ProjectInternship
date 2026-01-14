package org.example.dto.friend;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Builder
@Getter @Setter
public class FriendRequestUpdateDTO {
    @NotBlank(message = "FriendRequestUpdateDTO: must have a friendship id!")
    private String friendshipId;

    @NotBlank(message = "FriendRequestUpdateDTO: must have a operator id!")
    private String operatorId;

    @NotNull(message = "FriendRequestUpdateDTO: action can't be null")
    private Action action;

    private String alias; // 接受时设置备注
    private String category; // 接受时分组

    public enum Action {
        ACCEPT, REJECT, BLOCK, IGNORE
    }
}
