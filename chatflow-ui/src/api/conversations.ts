import api from './axios';
import { ConversationResponse, MessageResponse } from '@/types';

export const conversationsApi = {
  getConversations: async (): Promise<ConversationResponse[]> => {
    const response = await api.get<ConversationResponse[]>('/conversations');
    return response.data;
  },

  getOrCreateDirectConversation: async (otherUserId: number): Promise<ConversationResponse> => {
    const response = await api.post<ConversationResponse>(`/conversations/direct/${otherUserId}`);
    return response.data;
  },

  getMessages: async (conversationId: number, cursor?: number, limit = 30): Promise<MessageResponse[]> => {
    const response = await api.get<MessageResponse[]>(`/conversations/${conversationId}/messages`, {
      params: { cursor, limit },
    });
    return response.data;
  },

  markAsRead: async (conversationId: number): Promise<void> => {
    await api.post(`/conversations/${conversationId}/read`);
  },

  deleteMessage: async (messageId: number, forAll = false): Promise<void> => {
    await api.delete(`/messages/${messageId}`, {
      params: { forAll },
    });
  },
};
