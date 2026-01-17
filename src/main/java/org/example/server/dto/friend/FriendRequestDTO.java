package org.example.server.dto.friend;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Builder
@Getter @Setter
public class FriendRequestDTO {
    @NotBlank(message = "FriendRequestDTO: must have a sender id!")
    private String senderId;

    @NotBlank(message = "FriendRequestDTO: must have a receiver id!")
    private String receiverId;

    @Size(max = 200, message = "FriendRequestDTO: greeting message too long (>200)!")
    private String greeting;

    private String source; // SCAN/SEARCH/RECOMMENDATION

    // verification if sender can't make friends with reveiver
    public boolean isValid() {
        return senderId != null && receiverId != null && !senderId.equals(receiverId);
    }
}