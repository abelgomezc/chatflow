import { useState, useEffect, useRef, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import {
  ChatBubbleLeftRightIcon,
  UserGroupIcon,
  Cog6ToothIcon,
  ArrowRightOnRectangleIcon,
  PaperAirplaneIcon,
  PaperClipIcon,
  MicrophoneIcon,
  StopIcon,
  PlayIcon,
  PauseIcon,
  FaceSmileIcon,
} from '@heroicons/react/24/outline';
import { Avatar } from '@/components/ui/Avatar';
import { Spinner } from '@/components/ui/Spinner';
import { useAuth } from '@/hooks/useAuth';
import { useConversations } from '@/hooks/useConversations';
import { useMessages } from '@/hooks/useMessages';
import { useWebSocket } from '@/hooks/useWebSocket';
import { formatDate, truncateText, formatFileSize } from '@/utils/format';
import { ConversationResponse, MessageResponse, TypingEvent, ReactionEvent, ReactionResponse } from '@/types';
import { filesApi } from '@/api/files';
import { DocumentIcon, ArrowDownTrayIcon } from '@heroicons/react/24/outline';

// Common emoji reactions
const EMOJI_OPTIONS = ['👍', '❤️', '😂', '😮', '😢', '🔥'];

// Format audio duration
function formatDuration(seconds: number): string {
  const mins = Math.floor(seconds / 60);
  const secs = Math.floor(seconds % 60);
  return `${mins}:${secs.toString().padStart(2, '0')}`;
}

// Audio Player Component
function AudioPlayer({ src, duration }: { src: string; duration?: number | null }) {
  const audioRef = useRef<HTMLAudioElement>(null);
  const [isPlaying, setIsPlaying] = useState(false);
  const [currentTime, setCurrentTime] = useState(0);
  const [audioDuration, setAudioDuration] = useState(duration || 0);

  useEffect(() => {
    const audio = audioRef.current;
    if (!audio) return;

    const handleTimeUpdate = () => setCurrentTime(audio.currentTime);
    const handleLoadedMetadata = () => setAudioDuration(audio.duration);
    const handleEnded = () => {
      setIsPlaying(false);
      setCurrentTime(0);
    };

    audio.addEventListener('timeupdate', handleTimeUpdate);
    audio.addEventListener('loadedmetadata', handleLoadedMetadata);
    audio.addEventListener('ended', handleEnded);

    return () => {
      audio.removeEventListener('timeupdate', handleTimeUpdate);
      audio.removeEventListener('loadedmetadata', handleLoadedMetadata);
      audio.removeEventListener('ended', handleEnded);
    };
  }, []);

  const togglePlay = () => {
    const audio = audioRef.current;
    if (!audio) return;

    if (isPlaying) {
      audio.pause();
    } else {
      audio.play();
    }
    setIsPlaying(!isPlaying);
  };

  const progress = audioDuration > 0 ? (currentTime / audioDuration) * 100 : 0;

  return (
    <div className="flex items-center gap-3 min-w-[200px]">
      <audio ref={audioRef} src={src} preload="metadata" />
      <button
        onClick={togglePlay}
        className="p-2 rounded-full bg-white/20 hover:bg-white/30 transition-colors"
      >
        {isPlaying ? (
          <PauseIcon className="w-5 h-5" />
        ) : (
          <PlayIcon className="w-5 h-5" />
        )}
      </button>
      <div className="flex-1">
        <div className="h-1 bg-white/30 rounded-full overflow-hidden">
          <div
            className="h-full bg-white transition-all"
            style={{ width: `${progress}%` }}
          />
        </div>
        <div className="flex justify-between text-xs mt-1 opacity-75">
          <span>{formatDuration(currentTime)}</span>
          <span>{formatDuration(audioDuration)}</span>
        </div>
      </div>
    </div>
  );
}

// Emoji Picker Component
function EmojiPicker({
  onSelect,
  onClose,
}: {
  onSelect: (emoji: string) => void;
  onClose: () => void;
}) {
  const pickerRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const handleClickOutside = (e: MouseEvent) => {
      if (pickerRef.current && !pickerRef.current.contains(e.target as Node)) {
        onClose();
      }
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, [onClose]);

  return (
    <div
      ref={pickerRef}
      className="absolute bottom-full mb-2 left-0 bg-white dark:bg-gray-800 rounded-lg shadow-lg p-2 flex gap-1 z-10"
    >
      {EMOJI_OPTIONS.map((emoji) => (
        <button
          key={emoji}
          onClick={() => {
            onSelect(emoji);
            onClose();
          }}
          className="text-xl hover:bg-gray-100 dark:hover:bg-gray-700 p-1 rounded transition-colors"
        >
          {emoji}
        </button>
      ))}
    </div>
  );
}

// Message Reactions Display
function MessageReactions({
  reactions,
  userId,
  onToggleReaction,
}: {
  reactions: ReactionResponse[];
  userId: number;
  onToggleReaction: (emoji: string) => void;
}) {
  // Group reactions by emoji
  const grouped = reactions.reduce((acc, r) => {
    if (!acc[r.emoji]) {
      acc[r.emoji] = { count: 0, userReacted: false, users: [] };
    }
    acc[r.emoji].count++;
    acc[r.emoji].users.push(r.username);
    if (r.userId === userId) {
      acc[r.emoji].userReacted = true;
    }
    return acc;
  }, {} as Record<string, { count: number; userReacted: boolean; users: string[] }>);

  if (Object.keys(grouped).length === 0) return null;

  return (
    <div className="flex flex-wrap gap-1 mt-1">
      {Object.entries(grouped).map(([emoji, data]) => (
        <button
          key={emoji}
          onClick={() => onToggleReaction(emoji)}
          title={data.users.join(', ')}
          className={`text-xs px-1.5 py-0.5 rounded-full flex items-center gap-1 transition-colors ${
            data.userReacted
              ? 'bg-primary-100 dark:bg-primary-900 text-primary-700 dark:text-primary-300'
              : 'bg-gray-100 dark:bg-gray-700 text-gray-600 dark:text-gray-300 hover:bg-gray-200 dark:hover:bg-gray-600'
          }`}
        >
          <span>{emoji}</span>
          <span>{data.count}</span>
        </button>
      ))}
    </div>
  );
}

export function ChatPage() {
  const navigate = useNavigate();
  const { user, logout } = useAuth();
  const { conversations, isLoading, updateConversationInCache, incrementUnreadCount, resetUnreadCount } = useConversations();

  const [selectedConversation, setSelectedConversation] = useState<ConversationResponse | null>(null);
  const [messageText, setMessageText] = useState('');
  const [typingUsers, setTypingUsers] = useState<Map<number, string>>(new Map());
  const [isUploading, setIsUploading] = useState(false);
  const [localReactions, setLocalReactions] = useState<Map<number, ReactionResponse[]>>(new Map());
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const typingTimeoutRef = useRef<NodeJS.Timeout | null>(null);
  const fileInputRef = useRef<HTMLInputElement>(null);

  // Voice recording state
  const [isRecording, setIsRecording] = useState(false);
  const [recordingTime, setRecordingTime] = useState(0);
  const mediaRecorderRef = useRef<MediaRecorder | null>(null);
  const audioChunksRef = useRef<Blob[]>([]);
  const recordingIntervalRef = useRef<NodeJS.Timeout | null>(null);

  // Emoji picker state
  const [showEmojiPicker, setShowEmojiPicker] = useState<number | null>(null);

  const { messages, isLoading: messagesLoading, addMessage } = useMessages(selectedConversation?.id ?? null);

  // Merge messages with local reactions
  const messagesWithReactions = messages.map((msg) => {
    const localR = localReactions.get(msg.id);
    if (localR) {
      return { ...msg, reactions: localR };
    }
    return msg;
  });

  const handleMessage = useCallback((message: MessageResponse) => {
    if (selectedConversation && message.conversationId === selectedConversation.id) {
      addMessage(message);
    } else {
      incrementUnreadCount(message.conversationId);
    }
    updateConversationInCache(message.conversationId, {
      lastMessage: message.type === 'AUDIO' ? '🎤 Mensaje de voz' : message.content,
      lastMessageType: message.type,
      lastMessageAt: message.createdAt,
      lastMessageSenderId: message.senderId,
    });
  }, [selectedConversation, addMessage, incrementUnreadCount, updateConversationInCache]);

  const handleTyping = useCallback((event: TypingEvent) => {
    if (event.userId === user?.id) return;
    setTypingUsers((prev) => {
      const newMap = new Map(prev);
      if (event.isTyping) {
        newMap.set(event.userId, event.username);
      } else {
        newMap.delete(event.userId);
      }
      return newMap;
    });
  }, [user?.id]);

  const handleReaction = useCallback((event: ReactionEvent) => {
    setLocalReactions((prev) => {
      const newMap = new Map(prev);
      const currentReactions = newMap.get(event.messageId) ||
        messages.find((m) => m.id === event.messageId)?.reactions || [];

      let newReactions = [...currentReactions];
      if (event.added) {
        const exists = newReactions.some(
          (r) => r.userId === event.userId && r.emoji === event.emoji
        );
        if (!exists) {
          newReactions.push({
            id: Date.now(),
            messageId: event.messageId,
            userId: event.userId,
            username: event.username,
            emoji: event.emoji,
          });
        }
      } else {
        newReactions = newReactions.filter(
          (r) => !(r.userId === event.userId && r.emoji === event.emoji)
        );
      }
      newMap.set(event.messageId, newReactions);
      return newMap;
    });
  }, [messages]);

  const { isConnected, sendMessage, sendTyping, sendRead, sendReaction, removeReaction, subscribeToConversation } = useWebSocket({
    onMessage: handleMessage,
    onTyping: handleTyping,
    onReaction: handleReaction,
  });

  // Subscribe to selected conversation
  const selectedConversationId = selectedConversation?.id;
  useEffect(() => {
    if (selectedConversationId && isConnected) {
      subscribeToConversation(selectedConversationId);
      sendRead(selectedConversationId);
      resetUnreadCount(selectedConversationId);
    }
  }, [selectedConversationId, isConnected, subscribeToConversation, sendRead, resetUnreadCount]);

  // Scroll to bottom when messages change
  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleSendMessage = () => {
    if (!messageText.trim() || !selectedConversation) return;

    const clientMessageId = `${user?.id}-${Date.now()}`;

    sendMessage({
      conversationId: selectedConversation.id,
      content: messageText.trim(),
      type: 'TEXTO',
      clientMessageId,
    });

    setMessageText('');
    sendTyping(selectedConversation.id, false);
  };

  const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setMessageText(e.target.value);

    if (selectedConversation) {
      sendTyping(selectedConversation.id, true);

      if (typingTimeoutRef.current) {
        clearTimeout(typingTimeoutRef.current);
      }

      typingTimeoutRef.current = setTimeout(() => {
        sendTyping(selectedConversation.id, false);
      }, 3000);
    }
  };

  const handleKeyPress = (e: React.KeyboardEvent) => {
    if (e.key === 'Enter' && !e.shiftKey) {
      e.preventDefault();
      handleSendMessage();
    }
  };

  const handleFileSelect = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file || !selectedConversation) return;

    e.target.value = '';

    if (file.size > 50 * 1024 * 1024) {
      toast.error('El archivo es demasiado grande. Maximo 50MB.');
      return;
    }

    setIsUploading(true);
    try {
      const response = await filesApi.uploadFile(file);
      const isImage = file.type.startsWith('image/');
      const messageType = isImage ? 'IMAGEN' : 'ARCHIVO';
      const clientMessageId = `${user?.id}-${Date.now()}`;

      sendMessage({
        conversationId: selectedConversation.id,
        content: response.fileUrl,
        type: messageType,
        clientMessageId,
        fileUrl: response.fileUrl,
        thumbnailUrl: response.thumbnailUrl,
        fileName: response.fileName,
        fileSize: response.fileSize,
      });

      toast.success('Archivo enviado');
    } catch {
      toast.error('Error al subir el archivo');
    } finally {
      setIsUploading(false);
    }
  };

  // Voice recording handlers
  const startRecording = async () => {
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      const mediaRecorder = new MediaRecorder(stream, { mimeType: 'audio/webm' });
      mediaRecorderRef.current = mediaRecorder;
      audioChunksRef.current = [];

      mediaRecorder.ondataavailable = (e) => {
        if (e.data.size > 0) {
          audioChunksRef.current.push(e.data);
        }
      };

      mediaRecorder.onstop = async () => {
        stream.getTracks().forEach((track) => track.stop());

        if (audioChunksRef.current.length > 0 && selectedConversation) {
          const audioBlob = new Blob(audioChunksRef.current, { type: 'audio/webm' });
          const audioFile = new File([audioBlob], `audio_${Date.now()}.webm`, {
            type: 'audio/webm',
          });

          setIsUploading(true);
          try {
            const response = await filesApi.uploadFile(audioFile);
            const clientMessageId = `${user?.id}-${Date.now()}`;

            sendMessage({
              conversationId: selectedConversation.id,
              content: response.fileUrl,
              type: 'AUDIO',
              clientMessageId,
              fileUrl: response.fileUrl,
              fileName: response.fileName,
              fileSize: response.fileSize,
              audioDuration: recordingTime,
            });

            toast.success('Audio enviado');
          } catch {
            toast.error('Error al enviar el audio');
          } finally {
            setIsUploading(false);
          }
        }

        setRecordingTime(0);
      };

      mediaRecorder.start();
      setIsRecording(true);

      recordingIntervalRef.current = setInterval(() => {
        setRecordingTime((prev) => prev + 1);
      }, 1000);
    } catch {
      toast.error('No se pudo acceder al microfono');
    }
  };

  const stopRecording = () => {
    if (mediaRecorderRef.current && isRecording) {
      mediaRecorderRef.current.stop();
      setIsRecording(false);
      if (recordingIntervalRef.current) {
        clearInterval(recordingIntervalRef.current);
      }
    }
  };

  const cancelRecording = () => {
    if (mediaRecorderRef.current && isRecording) {
      mediaRecorderRef.current.stream.getTracks().forEach((track) => track.stop());
      setIsRecording(false);
      setRecordingTime(0);
      audioChunksRef.current = [];
      if (recordingIntervalRef.current) {
        clearInterval(recordingIntervalRef.current);
      }
    }
  };

  // Handle reaction toggle
  const handleToggleReaction = (messageId: number, emoji: string) => {
    const message = messagesWithReactions.find((m) => m.id === messageId);
    if (!message || !user) return;

    const userReaction = message.reactions?.find(
      (r) => r.userId === user.id && r.emoji === emoji
    );

    if (userReaction) {
      removeReaction(messageId, emoji);
    } else {
      sendReaction(messageId, emoji);
    }
  };

  const navItems = [
    { icon: ChatBubbleLeftRightIcon, label: 'Chats', active: true, onClick: () => {} },
    { icon: UserGroupIcon, label: 'Amigos', onClick: () => navigate('/friends') },
    { icon: Cog6ToothIcon, label: 'Configuracion', onClick: () => navigate('/configuracion') },
  ];

  return (
    <div className="h-screen flex bg-gray-50 dark:bg-gray-900">
      {/* Sidebar */}
      <div className="w-16 bg-gray-100 dark:bg-gray-800 flex flex-col items-center py-4 border-r border-gray-200 dark:border-gray-700">
        <div className="mb-8">
          <Avatar
            src={user?.avatarUrl}
            name={user?.fullName || user?.username || 'U'}
            size="md"
          />
        </div>

        <nav className="flex-1 space-y-4">
          {navItems.map((item, index) => (
            <button
              key={index}
              onClick={item.onClick}
              className={`p-3 rounded-xl transition-colors ${
                item.active
                  ? 'bg-primary-500 text-white'
                  : 'text-gray-500 hover:bg-gray-200 dark:hover:bg-gray-700'
              }`}
            >
              <item.icon className="w-6 h-6" />
            </button>
          ))}
        </nav>

        <button
          onClick={logout}
          className="p-3 text-gray-500 hover:bg-gray-200 dark:hover:bg-gray-700 rounded-xl"
        >
          <ArrowRightOnRectangleIcon className="w-6 h-6" />
        </button>
      </div>

      {/* Conversations List */}
      <div className="w-80 bg-white dark:bg-gray-800 border-r border-gray-200 dark:border-gray-700 flex flex-col">
        <div className="p-4 border-b border-gray-200 dark:border-gray-700">
          <div className="flex items-center gap-3">
            <Avatar
              src={user?.avatarUrl}
              name={user?.fullName || user?.username || 'U'}
              size="md"
            />
            <div className="flex-1 min-w-0">
              <h2 className="text-lg font-semibold text-gray-900 dark:text-white truncate">
                {user?.fullName || user?.username}
              </h2>
              <p className="text-sm text-gray-500 dark:text-gray-400 truncate">
                @{user?.username}
              </p>
            </div>
          </div>
        </div>

        <div className="flex-1 overflow-y-auto scrollbar-thin">
          {isLoading ? (
            <div className="flex justify-center py-8">
              <Spinner />
            </div>
          ) : conversations.length === 0 ? (
            <div className="text-center py-8 text-gray-500 dark:text-gray-400">
              No tienes conversaciones
            </div>
          ) : (
            conversations.map((conv) => (
              <button
                key={conv.id}
                onClick={() => setSelectedConversation(conv)}
                className={`w-full p-4 flex items-center gap-3 hover:bg-gray-50 dark:hover:bg-gray-700 transition-colors ${
                  selectedConversation?.id === conv.id ? 'bg-gray-100 dark:bg-gray-700' : ''
                }`}
              >
                <Avatar
                  src={conv.avatarUrl}
                  name={conv.name}
                  size="md"
                  isOnline={conv.isOnline}
                />
                <div className="flex-1 text-left min-w-0">
                  <div className="flex justify-between items-center">
                    <span className="font-medium text-gray-900 dark:text-white truncate">
                      {conv.name}
                    </span>
                    <span className="text-xs text-gray-500 dark:text-gray-400">
                      {formatDate(conv.lastMessageAt)}
                    </span>
                  </div>
                  <div className="flex justify-between items-center">
                    <span className="text-sm text-gray-500 dark:text-gray-400 truncate">
                      {conv.lastMessageType === 'AUDIO'
                        ? '🎤 Mensaje de voz'
                        : conv.lastMessage
                        ? truncateText(conv.lastMessage, 30)
                        : 'Sin mensajes'}
                    </span>
                    {conv.unreadCount > 0 && (
                      <span className="bg-primary-500 text-white text-xs rounded-full px-2 py-0.5 min-w-[20px] text-center">
                        {conv.unreadCount}
                      </span>
                    )}
                  </div>
                </div>
              </button>
            ))
          )}
        </div>
      </div>

      {/* Chat Area */}
      <div className="flex-1 flex flex-col">
        {selectedConversation ? (
          <>
            {/* Chat Header */}
            <div className="h-16 px-6 flex items-center border-b border-gray-200 dark:border-gray-700 bg-white dark:bg-gray-800">
              <Avatar
                src={selectedConversation.avatarUrl}
                name={selectedConversation.name}
                size="md"
                isOnline={selectedConversation.isOnline}
              />
              <div className="ml-3">
                <h3 className="font-semibold text-gray-900 dark:text-white">
                  {selectedConversation.name}
                </h3>
                <p className="text-sm text-gray-500 dark:text-gray-400">
                  {typingUsers.size > 0
                    ? `${Array.from(typingUsers.values()).join(', ')} escribiendo...`
                    : selectedConversation.isOnline
                    ? 'En linea'
                    : 'Desconectado'}
                </p>
              </div>
            </div>

            {/* Messages */}
            <div className="flex-1 overflow-y-auto p-4 space-y-4 scrollbar-thin bg-gray-50 dark:bg-gray-900">
              {messagesLoading ? (
                <div className="flex justify-center py-8">
                  <Spinner />
                </div>
              ) : (
                messagesWithReactions.map((msg) => (
                  <div
                    key={msg.id}
                    className={`flex items-end gap-2 ${msg.senderId === user?.id ? 'justify-end' : 'justify-start'}`}
                  >
                    {/* Avatar for other users */}
                    {msg.senderId !== user?.id && (
                      <Avatar
                        src={msg.senderAvatarUrl}
                        name={msg.senderName || 'Usuario'}
                        size="sm"
                      />
                    )}
                    <div className="relative group max-w-[65%]">
                      {/* Sender name for other users */}
                      {msg.senderId !== user?.id && (
                        <p className="text-xs text-gray-500 dark:text-gray-400 mb-1 ml-1">
                          {msg.senderName || 'Usuario'}
                        </p>
                      )}
                      <div
                        className={`rounded-2xl px-4 py-2 ${
                          msg.senderId === user?.id
                            ? 'bg-primary-500 text-white rounded-br-none'
                            : 'bg-white dark:bg-gray-800 text-gray-900 dark:text-white rounded-bl-none shadow'
                        }`}
                      >
                        {/* Render based on message type */}
                        {msg.type === 'AUDIO' && msg.fileUrl ? (
                          <AudioPlayer src={msg.fileUrl!} duration={msg.audioDuration} />
                        ) : msg.type === 'IMAGEN' && msg.fileUrl ? (
                          <div className="space-y-2">
                            <img
                              src={msg.fileUrl}
                              alt={msg.fileName || 'Imagen'}
                              className="max-w-full rounded-lg cursor-pointer hover:opacity-90"
                              onClick={() => window.open(msg.fileUrl!, '_blank')}
                            />
                            {msg.fileName && (
                              <p className="text-xs opacity-75">{msg.fileName}</p>
                            )}
                          </div>
                        ) : msg.type === 'ARCHIVO' && msg.fileUrl ? (
                          <a
                            href={msg.fileUrl}
                            target="_blank"
                            rel="noopener noreferrer"
                            className={`flex items-center gap-3 p-2 rounded-lg ${
                              msg.senderId === user?.id
                                ? 'bg-primary-600 hover:bg-primary-700'
                                : 'bg-gray-100 dark:bg-gray-700 hover:bg-gray-200 dark:hover:bg-gray-600'
                            }`}
                          >
                            <DocumentIcon className="w-10 h-10 flex-shrink-0" />
                            <div className="flex-1 min-w-0">
                              <p className="font-medium truncate">{msg.fileName || 'Archivo'}</p>
                              {msg.fileSize && (
                                <p className="text-xs opacity-75">{formatFileSize(msg.fileSize)}</p>
                              )}
                            </div>
                            <ArrowDownTrayIcon className="w-5 h-5 flex-shrink-0" />
                          </a>
                        ) : (
                          <p className="whitespace-pre-wrap break-words">{msg.content}</p>
                        )}
                        <p
                          className={`text-xs mt-1 ${
                            msg.senderId === user?.id ? 'text-primary-100' : 'text-gray-400'
                          }`}
                        >
                          {formatDate(msg.createdAt)}
                        </p>
                      </div>

                      {/* Reactions */}
                      {msg.reactions && msg.reactions.length > 0 && (
                        <MessageReactions
                          reactions={msg.reactions}
                          userId={user?.id || 0}
                          onToggleReaction={(emoji) => handleToggleReaction(msg.id, emoji)}
                        />
                      )}

                      {/* Emoji picker button */}
                      <div
                        className={`absolute top-1/2 -translate-y-1/2 opacity-0 group-hover:opacity-100 transition-opacity ${
                          msg.senderId === user?.id ? '-left-8' : '-right-8'
                        }`}
                      >
                        <button
                          onClick={() => setShowEmojiPicker(showEmojiPicker === msg.id ? null : msg.id)}
                          className="p-1 rounded-full bg-gray-100 dark:bg-gray-700 hover:bg-gray-200 dark:hover:bg-gray-600 text-gray-500"
                        >
                          <FaceSmileIcon className="w-4 h-4" />
                        </button>
                        {showEmojiPicker === msg.id && (
                          <EmojiPicker
                            onSelect={(emoji) => handleToggleReaction(msg.id, emoji)}
                            onClose={() => setShowEmojiPicker(null)}
                          />
                        )}
                      </div>
                    </div>
                  </div>
                ))
              )}
              <div ref={messagesEndRef} />
            </div>

            {/* Input */}
            <div className="p-4 bg-white dark:bg-gray-800 border-t border-gray-200 dark:border-gray-700">
              {isRecording ? (
                <div className="flex items-center gap-4">
                  <button
                    onClick={cancelRecording}
                    className="p-2 text-red-500 hover:bg-red-50 dark:hover:bg-red-900/20 rounded-full"
                  >
                    <StopIcon className="w-6 h-6" />
                  </button>
                  <div className="flex-1 flex items-center gap-2">
                    <span className="animate-pulse text-red-500">●</span>
                    <span className="text-gray-700 dark:text-gray-300">
                      Grabando... {formatDuration(recordingTime)}
                    </span>
                  </div>
                  <button
                    onClick={stopRecording}
                    className="p-2 bg-primary-500 text-white rounded-full hover:bg-primary-600"
                  >
                    <PaperAirplaneIcon className="w-6 h-6" />
                  </button>
                </div>
              ) : (
                <div className="flex items-center gap-2">
                  <button
                    onClick={() => fileInputRef.current?.click()}
                    disabled={isUploading}
                    className="p-2 text-gray-500 hover:bg-gray-100 dark:hover:bg-gray-700 rounded-full disabled:opacity-50"
                  >
                    {isUploading ? (
                      <Spinner />
                    ) : (
                      <PaperClipIcon className="w-6 h-6" />
                    )}
                  </button>
                  <input
                    ref={fileInputRef}
                    type="file"
                    onChange={handleFileSelect}
                    accept="image/jpeg,image/png,image/gif,image/webp,application/pdf,application/zip,text/plain,video/mp4,audio/*"
                    className="hidden"
                  />
                  <input
                    type="text"
                    value={messageText}
                    onChange={handleInputChange}
                    onKeyPress={handleKeyPress}
                    placeholder="Escribe un mensaje..."
                    className="flex-1 px-4 py-2 bg-gray-100 dark:bg-gray-700 rounded-full text-gray-900 dark:text-white placeholder-gray-500 focus:outline-none"
                  />
                  {messageText.trim() ? (
                    <button
                      onClick={handleSendMessage}
                      className="p-2 bg-primary-500 text-white rounded-full hover:bg-primary-600"
                    >
                      <PaperAirplaneIcon className="w-6 h-6" />
                    </button>
                  ) : (
                    <button
                      onClick={startRecording}
                      disabled={isUploading}
                      className="p-2 bg-primary-500 text-white rounded-full hover:bg-primary-600 disabled:opacity-50"
                    >
                      <MicrophoneIcon className="w-6 h-6" />
                    </button>
                  )}
                </div>
              )}
            </div>
          </>
        ) : (
          <div className="flex-1 flex items-center justify-center bg-gray-50 dark:bg-gray-900">
            <div className="text-center">
              <ChatBubbleLeftRightIcon className="w-16 h-16 mx-auto text-gray-300 dark:text-gray-600" />
              <p className="mt-4 text-gray-500 dark:text-gray-400">
                Selecciona una conversacion para empezar a chatear
              </p>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
