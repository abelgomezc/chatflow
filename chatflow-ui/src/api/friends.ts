import api from './axios';
import { FriendResponse, FriendRequestResponse } from '@/types';

export const friendsApi = {
  getFriends: async (): Promise<FriendResponse[]> => {
    const response = await api.get<FriendResponse[]>('/friends');
    return response.data;
  },

  getPendingRequestsReceived: async (): Promise<FriendRequestResponse[]> => {
    const response = await api.get<FriendRequestResponse[]>('/friends/requests/pending');
    return response.data;
  },

  getPendingRequestsSent: async (): Promise<FriendRequestResponse[]> => {
    const response = await api.get<FriendRequestResponse[]>('/friends/requests/sent');
    return response.data;
  },

  sendFriendRequest: async (userId: number): Promise<void> => {
    await api.post(`/friends/request/${userId}`);
  },

  acceptFriendRequest: async (requesterId: number): Promise<void> => {
    await api.put(`/friends/accept/${requesterId}`);
  },

  declineFriendRequest: async (requesterId: number): Promise<void> => {
    await api.put(`/friends/decline/${requesterId}`);
  },

  removeFriend: async (friendId: number): Promise<void> => {
    await api.delete(`/friends/${friendId}`);
  },

  blockUser: async (userId: number): Promise<void> => {
    await api.post(`/friends/block/${userId}`);
  },

  unblockUser: async (userId: number): Promise<void> => {
    await api.delete(`/friends/block/${userId}`);
  },
};
