package com.chatflow.message.service;

import com.chatflow.message.dto.MessageResponse;
import com.chatflow.message.dto.ReactionResponse;
import com.chatflow.message.dto.SendMessageRequest;

import java.util.List;

public interface MessageService {

    MessageResponse sendMessage(Long senderId, SendMessageRequest request);

    List<MessageResponse> getMessages(Long conversationId, Long userId, Long cursor, int limit);

    void markAsRead(Long conversationId, Long userId);

    void deleteMessage(Long messageId, Long userId, boolean forAll);

    ReactionResponse addReaction(Long messageId, Long userId, String emoji);

    void removeReaction(Long messageId, Long userId, String emoji);

    Long getConversationIdByMessageId(Long messageId);
}
