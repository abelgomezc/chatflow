package com.chatflow.message.service;

import com.chatflow.message.dto.ConversationResponse;
import com.chatflow.message.entity.Conversation;

import java.util.List;

public interface ConversationService {

    List<ConversationResponse> getUserConversations(Long userId);

    ConversationResponse getOrCreateDirectConversation(Long userId, Long otherUserId);

    Conversation getConversation(Long conversationId);

    void validateParticipant(Long conversationId, Long userId);

    List<Long> getParticipantIds(Long conversationId);

    List<Long> getOtherParticipantIds(Long conversationId, Long excludeUserId);
}
