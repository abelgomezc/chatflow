import { useEffect, useRef, useCallback, useState } from 'react';
import { Client, IMessage, StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import { useAuthStore } from '@/store/authStore';
import { MessageResponse, TypingEvent, ReadEvent, PresenceEvent, ReactionEvent, SendMessageRequest } from '@/types';

interface UseWebSocketOptions {
  onMessage?: (message: MessageResponse) => void;
  onTyping?: (event: TypingEvent) => void;
  onRead?: (event: ReadEvent) => void;
  onPresence?: (event: PresenceEvent) => void;
  onReaction?: (event: ReactionEvent) => void;
  onConnect?: () => void;
  onDisconnect?: () => void;
}

export function useWebSocket(options: UseWebSocketOptions = {}) {
  const { accessToken, isAuthenticated } = useAuthStore();
  const clientRef = useRef<Client | null>(null);
  const subscriptionsRef = useRef<Map<string, StompSubscription>>(new Map());
  const [isConnected, setIsConnected] = useState(false);
  const heartbeatIntervalRef = useRef<NodeJS.Timeout | null>(null);

  // Use refs for callbacks to avoid reconnection loops
  const optionsRef = useRef(options);
  optionsRef.current = options;

  const connect = useCallback(() => {
    if (!accessToken || clientRef.current?.connected) return;

    const client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      connectHeaders: {
        Authorization: `Bearer ${accessToken}`,
      },
      debug: (str) => {
        if (import.meta.env.DEV) {
          console.log('STOMP:', str);
        }
      },
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        setIsConnected(true);
        optionsRef.current.onConnect?.();

        // Subscribe to personal queue for direct messages
        const userQueueSub = client.subscribe('/user/queue/messages', (message: IMessage) => {
          const msg = JSON.parse(message.body) as MessageResponse;
          optionsRef.current.onMessage?.(msg);
        });
        subscriptionsRef.current.set('/user/queue/messages', userQueueSub);

        // Subscribe to presence updates
        const presenceSub = client.subscribe('/topic/presence', (message: IMessage) => {
          const event = JSON.parse(message.body) as PresenceEvent;
          optionsRef.current.onPresence?.(event);
        });
        subscriptionsRef.current.set('/topic/presence', presenceSub);

        // Start heartbeat
        heartbeatIntervalRef.current = setInterval(() => {
          if (client.connected) {
            client.publish({ destination: '/app/presence', body: '' });
          }
        }, 30000);
      },
      onDisconnect: () => {
        setIsConnected(false);
        optionsRef.current.onDisconnect?.();
        if (heartbeatIntervalRef.current) {
          clearInterval(heartbeatIntervalRef.current);
        }
      },
      onStompError: (frame) => {
        console.error('STOMP error:', frame);
      },
    });

    client.activate();
    clientRef.current = client;
  }, [accessToken]);

  const disconnect = useCallback(() => {
    if (heartbeatIntervalRef.current) {
      clearInterval(heartbeatIntervalRef.current);
    }
    subscriptionsRef.current.forEach((sub) => sub.unsubscribe());
    subscriptionsRef.current.clear();
    clientRef.current?.deactivate();
    clientRef.current = null;
    setIsConnected(false);
  }, []);

  const subscribeToConversation = useCallback((conversationId: number) => {
    if (!clientRef.current?.connected) return;

    const topic = `/topic/conversation/${conversationId}`;
    if (subscriptionsRef.current.has(topic)) return;

    const sub = clientRef.current.subscribe(topic, (message: IMessage) => {
      const msg = JSON.parse(message.body) as MessageResponse;
      optionsRef.current.onMessage?.(msg);
    });
    subscriptionsRef.current.set(topic, sub);

    // Subscribe to typing
    const typingTopic = `/topic/conversation/${conversationId}/typing`;
    const typingSub = clientRef.current.subscribe(typingTopic, (message: IMessage) => {
      const event = JSON.parse(message.body) as TypingEvent;
      optionsRef.current.onTyping?.(event);
    });
    subscriptionsRef.current.set(typingTopic, typingSub);

    // Subscribe to read events
    const readTopic = `/topic/conversation/${conversationId}/read`;
    const readSub = clientRef.current.subscribe(readTopic, (message: IMessage) => {
      const event = JSON.parse(message.body) as ReadEvent;
      optionsRef.current.onRead?.(event);
    });
    subscriptionsRef.current.set(readTopic, readSub);

    // Subscribe to reaction events
    const reactionTopic = `/topic/conversation/${conversationId}/reactions`;
    const reactionSub = clientRef.current.subscribe(reactionTopic, (message: IMessage) => {
      const event = JSON.parse(message.body) as ReactionEvent;
      optionsRef.current.onReaction?.(event);
    });
    subscriptionsRef.current.set(reactionTopic, reactionSub);
  }, []);

  const unsubscribeFromConversation = useCallback((conversationId: number) => {
    const topics = [
      `/topic/conversation/${conversationId}`,
      `/topic/conversation/${conversationId}/typing`,
      `/topic/conversation/${conversationId}/read`,
      `/topic/conversation/${conversationId}/reactions`,
    ];

    topics.forEach((topic) => {
      const sub = subscriptionsRef.current.get(topic);
      if (sub) {
        sub.unsubscribe();
        subscriptionsRef.current.delete(topic);
      }
    });
  }, []);

  const sendMessage = useCallback((request: SendMessageRequest) => {
    if (!clientRef.current?.connected) return;

    clientRef.current.publish({
      destination: '/app/chat.send',
      body: JSON.stringify(request),
    });
  }, []);

  const sendTyping = useCallback((conversationId: number, isTyping: boolean) => {
    if (!clientRef.current?.connected) return;

    clientRef.current.publish({
      destination: '/app/chat.typing',
      body: JSON.stringify({ conversationId, isTyping }),
    });
  }, []);

  const sendRead = useCallback((conversationId: number) => {
    if (!clientRef.current?.connected) return;

    clientRef.current.publish({
      destination: '/app/chat.read',
      body: JSON.stringify({ conversationId }),
    });
  }, []);

  const sendReaction = useCallback((messageId: number, emoji: string) => {
    if (!clientRef.current?.connected) return;

    clientRef.current.publish({
      destination: '/app/chat.reaction',
      body: JSON.stringify({ messageId, emoji }),
    });
  }, []);

  const removeReaction = useCallback((messageId: number, emoji: string) => {
    if (!clientRef.current?.connected) return;

    clientRef.current.publish({
      destination: '/app/chat.reaction.remove',
      body: JSON.stringify({ messageId, emoji }),
    });
  }, []);

  useEffect(() => {
    if (isAuthenticated && accessToken) {
      connect();
    }

    return () => {
      disconnect();
    };
  }, [isAuthenticated, accessToken, connect, disconnect]);

  return {
    isConnected,
    sendMessage,
    sendTyping,
    sendRead,
    sendReaction,
    removeReaction,
    subscribeToConversation,
    unsubscribeFromConversation,
  };
}
