package org.example.server.service.implementation;

import org.example.server.domain.Chat;
import org.example.server.dto.chat.*;
import org.example.server.exception.ChatException;
import org.example.server.repository.ChatRepository;
import org.example.server.repository.implementation.ChatRepositoryImplementation;
import org.example.server.service.ChatService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class ChatServiceImplementation implements ChatService {

    private final ChatRepository chatRepository;

    public ChatServiceImplementation() {
        this.chatRepository = new ChatRepositoryImplementation();
    }

    public ChatServiceImplementation(ChatRepository chatRepository) {
        this.chatRepository = Objects.requireNonNull(chatRepository, "chatRepository");
    }

    @Override
    public Chat createPrivateChat(PrivateChatCreateDTO dto) {
        // For homework simplicity: always create a new chat; no dedup check.
        String chatId = UUID.randomUUID().toString();
        Chat.ChatSettings settings = dto.getSettings() != null ? dto.getSettings() : new Chat.ChatSettings.Builder().build();

        Chat chat = new Chat(
                chatId,
                Chat.ChatType.PRIVATE,
                (dto.getName() == null || dto.getName().isBlank()) ? "private-chat" : dto.getName(),
                dto.getAvatar(),
                dto.getCreatorId(),
                settings
        );
        chat.setCreatedAt(LocalDateTime.now());

        chat.addMemberId(dto.getCreatorId());
        chat.addMemberId(dto.getTargetUserId());

        return chatRepository.save(chat);
    }

    @Override
    public Chat createGroupChat(GroupChatCreateDTO dto) {
        String chatId = UUID.randomUUID().toString();
        Chat.ChatSettings settings = dto.getSettings() != null ? dto.getSettings() : new Chat.ChatSettings.Builder().build();

        Chat chat = new Chat(
                chatId,
                Chat.ChatType.GROUP,
                (dto.getName() == null || dto.getName().isBlank()) ? "group-chat" : dto.getName(),
                dto.getAvatar(),
                dto.getCreatorId(),
                settings
        );
        chat.setCreatedAt(LocalDateTime.now());

        if (dto.getMemberIds() != null) {
            for (String memberId : dto.getMemberIds()) {
                if (memberId != null && !memberId.isBlank()) {
                    chat.addMemberId(memberId);
                }
            }
        }
        // ensure creator is included
        if (dto.getCreatorId() != null && !dto.getCreatorId().isBlank()) {
            chat.addMemberId(dto.getCreatorId());
        }

        int maxMembers = chat.getSettings() != null ? chat.getSettings().getMaximumMembers() : 10;
        if (chat.getMemberIds().size() > maxMembers) {
            throw ChatException.memberLimitExceeded(chatId);
        }

        return chatRepository.save(chat);
    }

    @Override
    public List<Chat> getUserChats(String userId) {
        if (userId == null || userId.isBlank()) return List.of();
        return chatRepository.findByMemberId(userId);
    }

    @Override
    public Chat getChatById(String chatId) {
        return chatRepository.findById(chatId)
                .orElseThrow(() -> ChatException.notFound(chatId));
    }

    @Override
    public Chat updateChat(ChatUpdateDTO dto) {
        if (dto == null) {
            throw ChatException.invalidOperation("updateChat with null dto");
        }
        if (!dto.hasChanges()) {
            return getChatById(dto.getChatId());
        }

        Chat chat = getChatById(dto.getChatId());

        if (!chatRepository.isMember(dto.getChatId(), dto.getOperatorId())) {
            throw ChatException.notMember(dto.getChatId(), dto.getOperatorId());
        }

        // Homework: allow any member to update basic profile.
        if (dto.getName() != null) chat.setName(dto.getName());
        if (dto.getAvatar() != null) chat.setAvatar(dto.getAvatar());
        if (dto.getSettings() != null) chat.setSettings(dto.getSettings());

        return chatRepository.save(chat);
    }

    @Override
    public void addToChat(ChatMemberUpdateDTO dto) {
        if (dto == null) {
            throw ChatException.invalidOperation("addToChat with null dto");
        }

        Chat chat = getChatById(dto.getChatId());

        if (!chatRepository.isMember(dto.getChatId(), dto.getOperatorId())) {
            throw ChatException.notMember(dto.getChatId(), dto.getOperatorId());
        }

        // settings: allowAddMembers
        if (chat.getSettings() != null && !chat.getSettings().isAllowAddMembers()) {
            throw ChatException.invalidOperation("chat does not allow adding members");
        }

        int maxMembers = chat.getSettings() != null ? chat.getSettings().getMaximumMembers() : 10;
        // approximate current count: members set from repository
        if (chat.getMemberIds().size() >= maxMembers && !chatRepository.isMember(dto.getChatId(), dto.getTargetUserId())) {
            throw ChatException.memberLimitExceeded(dto.getChatId());
        }

        chatRepository.addMember(dto.getChatId(), dto.getTargetUserId());
    }

    @Override
    public void removeFromChat(ChatMemberUpdateDTO dto) {
        if (dto == null) {
            throw ChatException.invalidOperation("removeFromChat with null dto");
        }

        Chat chat = getChatById(dto.getChatId());

        if (!chatRepository.isMember(dto.getChatId(), dto.getOperatorId())) {
            throw ChatException.notMember(dto.getChatId(), dto.getOperatorId());
        }

        // Homework rule:
        // - anyone can remove themselves
        // - creator can remove others
        boolean isSelf = dto.getOperatorId().equals(dto.getTargetUserId());
        boolean isOwner = dto.getOperatorId().equals(chat.getCreatorId());
        if (!isSelf && !isOwner) {
            throw ChatException.invalidOperation("only owner can remove other members");
        }

        // if owner tries to remove self, treat as disband for group; for private, just remove.
        if (isOwner && isSelf && chat.getType() == Chat.ChatType.GROUP) {
            disbandChat(dto.getChatId(), dto.getOperatorId());
            return;
        }

        chatRepository.removeMember(dto.getChatId(), dto.getTargetUserId());
    }

    @Override
    public void updateMember(ChatMemberUpdateDTO dto) {
        // Member metadata isn't persisted in current schema/repository.
        // Keep as no-op for now to satisfy API contract.
        if (dto == null) {
            throw ChatException.invalidOperation("updateMember with null dto");
        }
        // Validate chat exists & operator is member
        if (!chatRepository.isMember(dto.getChatId(), dto.getOperatorId())) {
            throw ChatException.notMember(dto.getChatId(), dto.getOperatorId());
        }
    }

    @Override
    public List<ChatMemberDTO> getChatMembers(String chatId) {
        Chat chat = getChatById(chatId);
        if (chat.getMemberIds() == null || chat.getMemberIds().isEmpty()) {
            return List.of();
        }
        List<ChatMemberDTO> list = new ArrayList<>();
        for (String memberId : chat.getMemberIds()) {
            list.add(ChatMemberDTO.builder()
                    .userId(memberId)
                    .role(memberId.equals(chat.getCreatorId()) ? "OWNER" : "MEMBER")
                    .status(ChatMemberDTO.ChatMemberStatus.ACTIVE)
                    .build());
        }
        return list;
    }

    @Override
    public void disbandChat(String chatId, String operatorId) {
        Chat chat = getChatById(chatId);
        if (!Objects.equals(chat.getCreatorId(), operatorId)) {
            throw ChatException.invalidOperation("only creator can disband chat");
        }
        chatRepository.deleteById(chatId);
    }

    @Override
    public void updateChatSettings(ChatSettingUpdateDTO dto) {
        if (dto == null) {
            throw ChatException.invalidOperation("updateChatSettings with null dto");
        }
        Chat chat = getChatById(dto.getChatId());

        if (!chatRepository.isMember(dto.getChatId(), dto.getOperatorId())) {
            throw ChatException.notMember(dto.getChatId(), dto.getOperatorId());
        }

        // Homework rule: only creator can change settings (simple)
        if (!dto.getOperatorId().equals(chat.getCreatorId())) {
            throw ChatException.invalidOperation("only creator can update chat settings");
        }

        if (dto.getSettings() != null) {
            chat.setSettings(dto.getSettings());
        }

        chatRepository.save(chat);
    }

    @Override
    public boolean isMember(String chatId, String userId) {
        if (chatId == null || chatId.isBlank() || userId == null || userId.isBlank()) return false;
        return chatRepository.isMember(chatId, userId);
    }
}
