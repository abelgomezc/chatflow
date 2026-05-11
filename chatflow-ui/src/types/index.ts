// Auth types
export interface LoginRequest {
  usernameOrEmail: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  email: string;
  password: string;
  fullName: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  user: UserResponse;
}

// User types
export interface UserResponse {
  id: number;
  username: string;
  email: string | null;
  fullName: string;
  bio: string | null;
  avatarUrl: string | null;
  statusMessage: string | null;
  theme: string;
  language: string;
  notificationsEnabled: boolean;
  soundEnabled: boolean;
  lastSeen: string | null;
  createdAt: string;
}

export interface UserSettings {
  theme: string;
  language: string;
  notificationsEnabled: boolean;
  soundEnabled: boolean;
}

export interface UpdateProfileRequest {
  fullName?: string;
  bio?: string;
  statusMessage?: string;
}

export interface UpdateSettingsRequest {
  theme?: string;
  language?: string;
  notificationsEnabled?: boolean;
  soundEnabled?: boolean;
}

export interface UserSearchResult {
  id: number;
  username: string;
  fullName: string;
  avatarUrl: string | null;
  statusMessage: string | null;
}

// Friend types
export interface FriendResponse {
  id: number;
  username: string;
  fullName: string;
  avatarUrl: string | null;
  statusMessage: string | null;
  isOnline: boolean;
  lastSeen: string | null;
}

export interface FriendRequestResponse {
  friendshipId: number;
  userId: number;
  username: string;
  fullName: string;
  avatarUrl: string | null;
  requestedAt: string;
}

// Conversation types
export type ConversationType = 'DIRECTA' | 'GRUPO';

export interface ConversationResponse {
  id: number;
  type: ConversationType;
  name: string;
  avatarUrl: string | null;
  lastMessage: string | null;
  lastMessageType: string | null;
  lastMessageSenderId: number | null;
  lastMessageAt: string | null;
  unreadCount: number;
  otherUserId: number | null;
  isOnline: boolean;
}

// Message types
export type MessageType = 'TEXTO' | 'IMAGEN' | 'ARCHIVO' | 'SISTEMA' | 'AUDIO';

export interface ReactionResponse {
  id: number;
  messageId: number;
  userId: number;
  username: string;
  emoji: string;
}

export interface MessageResponse {
  id: number;
  conversationId: number;
  senderId: number;
  senderName: string | null;
  senderAvatarUrl: string | null;
  content: string | null;
  type: MessageType;
  fileUrl: string | null;
  fileName: string | null;
  fileSize: number | null;
  mimeType: string | null;
  thumbnailUrl: string | null;
  audioDuration: number | null;
  replyToMessageId: number | null;
  clientMessageId: string | null;
  readByUserIds: number[];
  reactions: ReactionResponse[];
  createdAt: string;
}

export interface SendMessageRequest {
  conversationId: number;
  content?: string;
  type?: MessageType;
  fileUrl?: string;
  fileName?: string;
  fileSize?: number;
  mimeType?: string;
  thumbnailUrl?: string;
  audioDuration?: number;
  replyToMessageId?: number;
  clientMessageId?: string;
}

export interface ReactionEvent {
  messageId: number;
  conversationId: number;
  userId: number;
  username: string;
  emoji: string;
  added: boolean;
}

export interface TypingEvent {
  conversationId: number;
  userId: number;
  username: string;
  isTyping: boolean;
}

export interface ReadEvent {
  conversationId: number;
  userId: number;
  readAt: string;
}

// File types
export interface FileUploadResponse {
  fileUrl: string;
  thumbnailUrl: string | null;
  fileName: string;
  fileSize: number;
  mimeType: string;
}

// Error type
export interface ErrorResponse {
  code: string;
  message: string;
  timestamp: string;
  path: string;
}

// Presence type
export interface PresenceEvent {
  userId: number;
  status: 'online' | 'offline';
}
