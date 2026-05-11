import { useMutation } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { authApi } from '@/api/auth';
import { useAuthStore } from '@/store/authStore';
import { useThemeStore } from '@/store/themeStore';
import { LoginRequest, RegisterRequest } from '@/types';

export function useAuth() {
  const navigate = useNavigate();
  const { setAuth, logout: clearAuth, isAuthenticated, user } = useAuthStore();
  const { initializeTheme } = useThemeStore();

  const loginMutation = useMutation({
    mutationFn: (data: LoginRequest) => authApi.login(data),
    onSuccess: (response) => {
      setAuth(response.accessToken, response.refreshToken, response.user);
      initializeTheme(response.user.theme);
      toast.success('Bienvenido a ChatFlow');
      navigate('/chat');
    },
    onError: () => {
      toast.error('Credenciales invalidas');
    },
  });

  const registerMutation = useMutation({
    mutationFn: (data: RegisterRequest) => authApi.register(data),
    onSuccess: (response) => {
      setAuth(response.accessToken, response.refreshToken, response.user);
      initializeTheme(response.user.theme);
      toast.success('Cuenta creada exitosamente');
      navigate('/chat');
    },
    onError: (error: any) => {
      const message = error.response?.data?.message || 'Error al crear la cuenta';
      toast.error(message);
    },
  });

  const logout = async () => {
    try {
      const refreshToken = useAuthStore.getState().refreshToken;
      if (refreshToken) {
        await authApi.logout(refreshToken);
      }
    } catch (error) {
      console.error('Error during logout:', error);
    } finally {
      clearAuth();
      navigate('/login');
      toast.success('Sesion cerrada');
    }
  };

  return {
    login: loginMutation.mutate,
    register: registerMutation.mutate,
    logout,
    isLoading: loginMutation.isPending || registerMutation.isPending,
    isAuthenticated,
    user,
  };
}
