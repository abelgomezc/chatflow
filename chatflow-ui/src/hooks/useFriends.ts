import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import toast from 'react-hot-toast';
import { friendsApi } from '@/api/friends';

export function useFriends() {
  const queryClient = useQueryClient();

  const friendsQuery = useQuery({
    queryKey: ['friends'],
    queryFn: friendsApi.getFriends,
    staleTime: 30000,
  });

  const pendingReceivedQuery = useQuery({
    queryKey: ['friendRequests', 'received'],
    queryFn: friendsApi.getPendingRequestsReceived,
    staleTime: 30000,
  });

  const pendingSentQuery = useQuery({
    queryKey: ['friendRequests', 'sent'],
    queryFn: friendsApi.getPendingRequestsSent,
    staleTime: 30000,
  });

  const sendRequestMutation = useMutation({
    mutationFn: friendsApi.sendFriendRequest,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['friendRequests', 'sent'] });
      toast.success('Solicitud enviada');
    },
    onError: (error: any) => {
      toast.error(error.response?.data?.message || 'Error al enviar solicitud');
    },
  });

  const acceptRequestMutation = useMutation({
    mutationFn: friendsApi.acceptFriendRequest,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['friends'] });
      queryClient.invalidateQueries({ queryKey: ['friendRequests', 'received'] });
      toast.success('Solicitud aceptada');
    },
    onError: () => {
      toast.error('Error al aceptar solicitud');
    },
  });

  const declineRequestMutation = useMutation({
    mutationFn: friendsApi.declineFriendRequest,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['friendRequests', 'received'] });
      toast.success('Solicitud rechazada');
    },
    onError: () => {
      toast.error('Error al rechazar solicitud');
    },
  });

  const removeFriendMutation = useMutation({
    mutationFn: friendsApi.removeFriend,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['friends'] });
      toast.success('Amigo eliminado');
    },
    onError: () => {
      toast.error('Error al eliminar amigo');
    },
  });

  const blockUserMutation = useMutation({
    mutationFn: friendsApi.blockUser,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['friends'] });
      toast.success('Usuario bloqueado');
    },
    onError: () => {
      toast.error('Error al bloquear usuario');
    },
  });

  return {
    friends: friendsQuery.data ?? [],
    pendingReceived: pendingReceivedQuery.data ?? [],
    pendingSent: pendingSentQuery.data ?? [],
    isLoading: friendsQuery.isLoading,
    sendRequest: sendRequestMutation.mutate,
    acceptRequest: acceptRequestMutation.mutate,
    declineRequest: declineRequestMutation.mutate,
    removeFriend: removeFriendMutation.mutate,
    blockUser: blockUserMutation.mutate,
    refetch: () => {
      friendsQuery.refetch();
      pendingReceivedQuery.refetch();
      pendingSentQuery.refetch();
    },
  };
}
