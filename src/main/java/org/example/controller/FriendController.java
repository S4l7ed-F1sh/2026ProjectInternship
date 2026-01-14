package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.domain.Friendship;
import org.example.dto.common.ApiResponse;
import org.example.dto.friend.FriendQueryDTO;
import org.example.dto.friend.FriendRequestDTO;
import org.example.dto.friend.FriendUpdateDTO;
import org.example.dto.friend.FriendshipDTO;
import org.example.exception.AuthenticationException;
import org.example.exception.FriendException;
import org.example.service.AuthService;
import org.example.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/friends")
@Validated
@Slf4j
public class FriendController {

    private final FriendService friendService;
    private final AuthService authService;

    @Autowired
    public FriendController(FriendService friendService, AuthService authService) {
        this.friendService = friendService;
        this.authService = authService;
    }

    /**
     * 发送好友请求
     */
    @PostMapping("/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<FriendshipDTO> sendFriendRequest(@Valid @RequestBody FriendRequestDTO dto,
                                                        @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(dto.getSenderId())) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        if (userId.equals(dto.getReceiverId())) {
            throw FriendException.cannotAddSelf();
        }

        Friendship friendship = friendService.sendFriendRequest(dto);
        return ApiResponse.success(FriendshipDTO.fromFriendship(friendship), "Successfully send friendship request");
    }

    /**
     * 获取好友请求列表
     */
    @GetMapping("/requests")
    public ApiResponse<List<FriendshipDTO>> getFriendRequests(
            @RequestParam(defaultValue = "PENDING") Friendship.FriendshipStatus status,
            @RequestHeader("Authorization") String token) {

        String userId = authService.validateToken(token);

        List<Friendship> requests = friendService.getFriendRequests(userId, status);
        List<FriendshipDTO> requestDTOs = requests.stream()
                .map(FriendshipDTO::fromFriendship)
                .collect(Collectors.toList());

        return ApiResponse.success(requestDTOs);
    }

    /**
     * 接受好友请求
     */
    @PutMapping("/requests/{requestId}/accept")
    public ApiResponse<FriendshipDTO> acceptFriendRequest(@PathVariable String requestId,
                                                          @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        Friendship friendship = friendService.acceptFriendRequest(requestId, userId);
        return ApiResponse.success(FriendshipDTO.fromFriendship(friendship), "Friend request accepted");
    }

    /**
     * 拒绝好友请求
     */
    @PutMapping("/requests/{requestId}/reject")
    public ApiResponse<Void> rejectFriendRequest(@PathVariable String requestId,
                                                 @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        friendService.rejectFriendRequest(requestId, userId);
        return ApiResponse.success(null, "好友请求已拒绝");
    }

    /**
     * 获取好友列表
     */
    @GetMapping
    public ApiResponse<List<FriendshipDTO>> getFriends(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean isStarred,
            @RequestHeader("Authorization") String token) {

        String userId = authService.validateToken(token);

        FriendQueryDTO query = new FriendQueryDTO();
        query.setUserId(userId);
        query.setCategory(category);
        query.setIsStarred(isStarred);
        query.setStatuses(List.of(Friendship.FriendshipStatus.ACCEPTED));

        List<Friendship> friends = friendService.getFriends(query);
        List<FriendshipDTO> friendDTOs = friends.stream()
                .map(FriendshipDTO::fromFriendship)
                .collect(Collectors.toList());

        return ApiResponse.success(friendDTOs);
    }

    /**
     * 获取好友详情
     */
    @GetMapping("/{friendId}")
    public ApiResponse<FriendshipDTO> getFriend(@PathVariable String friendId,
                                                @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        Friendship friendship = friendService.getFriendship(userId, friendId);
        return ApiResponse.success(FriendshipDTO.fromFriendship(friendship));
    }

    /**
     * 更新好友信息（备注、分组等）
     */
    @PutMapping("/{friendId}")
    public ApiResponse<FriendshipDTO> updateFriend(@PathVariable String friendId,
                                                   @Valid @RequestBody FriendUpdateDTO dto,
                                                   @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(dto.getUserId()) || !friendId.equals(dto.getFriendId())) {
            throw AuthenticationException.permissionDenied("只能更新自己的好友关系");
        }

        Friendship friendship = friendService.updateFriend(dto);
        return ApiResponse.success(FriendshipDTO.fromFriendship(friendship), "Successfully update friend");
    }

    /**
     * 删除好友
     */
    @DeleteMapping("/{friendId}")
    public ApiResponse<Void> deleteFriend(@PathVariable String friendId,
                                          @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        friendService.deleteFriend(userId, friendId);
        return ApiResponse.success(null, "Successfully delete friend");
    }

    /**
     * 屏蔽用户
     */
    @PostMapping("/{targetId}/block")
    public ApiResponse<FriendshipDTO> blockUser(@PathVariable String targetId,
                                                @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        Friendship friendship = friendService.blockUser(userId, targetId);
        return ApiResponse.success(FriendshipDTO.fromFriendship(friendship), "Target user blocked");
    }

    /**
     * 解除屏蔽
     */
    @PostMapping("/{targetId}/unblock")
    public ApiResponse<Void> unblockUser(@PathVariable String targetId,
                                         @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        friendService.unblockUser(userId, targetId);
        return ApiResponse.success(null, "Target user unblocked");
    }

    /**
     * 搜索好友
     */
    @GetMapping("/search")
    public ApiResponse<List<FriendshipDTO>> searchFriends(
            @RequestParam String keyword,
            @RequestHeader("Authorization") String token) {

        String userId = authService.validateToken(token);

        List<Friendship> friends = friendService.searchFriends(userId, keyword);
        List<FriendshipDTO> friendDTOs = friends.stream()
                .map(FriendshipDTO::fromFriendship)
                .collect(Collectors.toList());

        return ApiResponse.success(friendDTOs);
    }

    /**
     * 验证是否为好友
     */
    @GetMapping("/{friendId}/check")
    public ApiResponse<Boolean> checkFriendship(@PathVariable String friendId,
                                                @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        boolean isFriend = friendService.isFriend(userId, friendId);
        return ApiResponse.success(isFriend);
    }
}
