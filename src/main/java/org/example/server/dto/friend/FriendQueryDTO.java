package org.example.server.dto.friend;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.example.server.domain.Friendship;

import java.util.List;

@Getter @Setter
@Builder
public class FriendQueryDTO {
    private String userId;
    private String keyword;
    private List<Friendship.FriendshipStatus> statuses;
    private String category;
    private Boolean isStarred;
    private Boolean isOnline;
    private String sortBy = "createdAt";
    private String sortOrder = "desc";
    private int page = 0;
    private int size = 100;

    // verification
    public boolean hasStatusFilter() {
        return statuses != null && !statuses.isEmpty();
    }
}
