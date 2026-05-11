import { useQuery, useQueryClient, useInfiniteQuery } from '@tanstack/react-query';
import { useCallback } from 'react';
import { conversationsApi } from '@/api/conversations';
import { MessageResponse } from '@/types';

export function useMessages(conversationId: number | null) {
  const queryClient = useQueryClient();

  const messagesQuery = useInfiniteQuery({
    queryKey: ['messages', conversationId],
    queryFn: async ({ pageParam }) => {
      if (!conversationId) return [];
      return conversationsApi.getMessages(conversationId, pageParam, 30);
    },
    initialPageParam: undefined as number | undefined,
    getNextPageParam: (lastPage) => {
      if (lastPage.length < 30) return undefined;
      return lastPage[0]?.id; // Cursor is the oldest message ID
    },
    enabled: !!conversationId,
    staleTime: 60000, // 1 minute
  });

  const allMessages = messagesQuery.data?.pages.flat() ?? [];

  const addMessage = useCallback(
    (message: MessageResponse) => {
      queryClient.setQueryData<typeof messagesQuery.data>(['messages', conversationId], (old) => {
        if (!old) return { pages: [[message]], pageParams: [undefined] };

        // Check for duplicate
        const allMessages = old.pages.flat();
        if (allMessages.some((m) => m.id === message.id || m.clientMessageId === message.clientMessageId)) {
          return old;
        }

        // Add to the last page (most recent messages)
        const newPages = [...old.pages];
        newPages[newPages.length - 1] = [...newPages[newPages.length - 1], message];
        return { ...old, pages: newPages };
      });
    },
    [conversationId, queryClient]
  );

  const updateMessageReadStatus = useCallback(
    (userId: number) => {
      queryClient.setQueryData<typeof messagesQuery.data>(['messages', conversationId], (old) => {
        if (!old) return old;

        return {
          ...old,
          pages: old.pages.map((page) =>
            page.map((msg) => {
              if (!msg.readByUserIds.includes(userId)) {
                return { ...msg, readByUserIds: [...msg.readByUserIds, userId] };
              }
              return msg;
            })
          ),
        };
      });
    },
    [conversationId, queryClient]
  );

  return {
    messages: allMessages,
    isLoading: messagesQuery.isLoading,
    isFetchingNextPage: messagesQuery.isFetchingNextPage,
    hasNextPage: messagesQuery.hasNextPage,
    fetchNextPage: messagesQuery.fetchNextPage,
    addMessage,
    updateMessageReadStatus,
  };
}
