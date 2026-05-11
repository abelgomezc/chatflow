import api from './axios';
import { UserResponse, UserSettings, UpdateProfileRequest, UpdateSettingsRequest, UserSearchResult } from '@/types';

export const userApi = {
  getCurrentUser: async (): Promise<UserResponse> => {
    const response = await api.get<UserResponse>('/usuarios/yo');
    return response.data;
  },

  updateProfile: async (data: UpdateProfileRequest): Promise<UserResponse> => {
    const response = await api.put<UserResponse>('/usuarios/yo', data);
    return response.data;
  },

  updateAvatar: async (file: File): Promise<{ avatarUrl: string }> => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await api.put<{ avatarUrl: string }>('/usuarios/yo/avatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  },

  deleteAvatar: async (): Promise<void> => {
    await api.delete('/usuarios/yo/avatar');
  },

  getSettings: async (): Promise<UserSettings> => {
    const response = await api.get<UserSettings>('/usuarios/yo/preferencias');
    return response.data;
  },

  updateSettings: async (data: UpdateSettingsRequest): Promise<UserSettings> => {
    const response = await api.put<UserSettings>('/usuarios/yo/preferencias', data);
    return response.data;
  },

  searchUsers: async (query: string): Promise<UserSearchResult[]> => {
    const response = await api.get<UserSearchResult[]>('/usuarios/buscar', {
      params: { q: query },
    });
    return response.data;
  },

  getPublicProfile: async (username: string): Promise<UserResponse> => {
    const response = await api.get<UserResponse>(`/usuarios/${username}`);
    return response.data;
  },
};
