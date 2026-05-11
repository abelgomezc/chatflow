import { useCallback } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { conversationsApi } from '@/api/conversations';
import { ConversationResponse } from '@/types';

export function useConversations() {
  const queryClient = useQueryClient();

  const conversationsQuery = useQuery({
    queryKey: ['conversations'],
    queryFn: conversationsApi.getConversations,
    staleTime: 30000, // 30 seconds
  });

  const createDirectConversationMutation = useMutation({
    mutationFn: (otherUserId: number) => conversationsApi.getOrCreateDirectConversation(otherUserId),
    onSuccess: (newConversation) => {
      queryClient.setQueryData<ConversationResponse[]>(['conversations'], (old) => {
        if (!old) return [newConversation];
        const exists = old.find((c) => c.id === newConversation.id);
        if (exists) return old;
        return [newConversation, ...old];
      });
    },
  });

  const updateConversationInCache = useCallback((conversationId: number, updates: Partial<ConversationResponse>) => {
    queryClient.setQueryData<ConversationResponse[]>(['conversations'], (old) => {
      if (!old) return old;
      return old.map((c) => (c.id === conversationId ? { ...c, ...updates } : c));
    });
  }, [queryClient]);

  const incrementUnreadCount = useCallback((conversationId: number) => {
    queryClient.setQueryData<ConversationResponse[]>(['conversations'], (old) => {
      if (!old) return old;
      return old.map((c) =>
        c.id === conversationId ? { ...c, unreadCount: c.unreadCount + 1 } : c
      );
    });
  }, [queryClient]);

  const resetUnreadCount = useCallback((conversationId: number) => {
    queryClient.setQueryData<ConversationResponse[]>(['conversations'], (old) => {
      if (!old) return old;
      return old.map((c) => (c.id === conversationId ? { ...c, unreadCount: 0 } : c));
    });
  }, [queryClient]);

  return {
    conversations: conversationsQuery.data ?? [],
    isLoading: conversationsQuery.isLoading,
    error: conversationsQuery.error,
    refetch: conversationsQuery.refetch,
    createDirectConversation: createDirectConversationMutation.mutateAsync,
    isCreating: createDirectConversationMutation.isPending,
    updateConversationInCache,
    incrementUnreadCount,
    resetUnreadCount,
  };
}
