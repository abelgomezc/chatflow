import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  ChatBubbleLeftRightIcon,
  UserGroupIcon,
  Cog6ToothIcon,
  ArrowRightOnRectangleIcon,
  MagnifyingGlassIcon,
  UserPlusIcon,
  CheckIcon,
  XMarkIcon,
} from '@heroicons/react/24/outline';
import { Avatar } from '@/components/ui/Avatar';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Spinner } from '@/components/ui/Spinner';
import { useAuth } from '@/hooks/useAuth';
import { useFriends } from '@/hooks/useFriends';
import { useConversations } from '@/hooks/useConversations';
import { userApi } from '@/api/users';
import { UserSearchResult } from '@/types';
import { formatLastSeen } from '@/utils/format';

export function FriendsPage() {
  const navigate = useNavigate();
  const { logout } = useAuth();
  const { friends, pendingReceived, isLoading, sendRequest, acceptRequest, declineRequest, removeFriend, blockUser } = useFriends();
  const { createDirectConversation } = useConversations();

  const [activeTab, setActiveTab] = useState<'friends' | 'requests' | 'search'>('friends');
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState<UserSearchResult[]>([]);
  const [isSearching, setIsSearching] = useState(false);

  const handleSearch = async () => {
    if (searchQuery.length < 2) return;
    setIsSearching(true);
    try {
      const results = await userApi.searchUsers(searchQuery);
      setSearchResults(results);
    } finally {
      setIsSearching(false);
    }
  };

  const handleStartChat = async (userId: number) => {
    const conversation = await createDirectConversation(userId);
    navigate('/chat', { state: { conversationId: conversation.id } });
  };

  const navItems = [
    { icon: ChatBubbleLeftRightIcon, label: 'Chats', onClick: () => navigate('/chat') },
    { icon: UserGroupIcon, label: 'Amigos', active: true, onClick: () => {} },
    { icon: Cog6ToothIcon, label: 'Configuracion', onClick: () => navigate('/configuracion') },
  ];

  return (
    <div className="h-screen flex bg-gray-50 dark:bg-gray-900">
      {/* Sidebar */}
      <div className="w-16 bg-gray-100 dark:bg-gray-800 flex flex-col items-center py-4 border-r border-gray-200 dark:border-gray-700">
        <div className="mb-8">
          <span className="text-2xl font-bold text-primary-500">C</span>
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

      {/* Main Content */}
      <div className="flex-1 bg-white dark:bg-gray-800">
        <div className="max-w-2xl mx-auto p-6">
          <h1 className="text-2xl font-bold text-gray-900 dark:text-white mb-6">Amigos</h1>

          {/* Tabs */}
          <div className="flex space-x-2 mb-6">
            <button
              onClick={() => setActiveTab('friends')}
              className={`px-4 py-2 rounded-lg font-medium ${
                activeTab === 'friends'
                  ? 'bg-primary-500 text-white'
                  : 'bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300'
              }`}
            >
              Mis amigos ({friends.length})
            </button>
            <button
              onClick={() => setActiveTab('requests')}
              className={`px-4 py-2 rounded-lg font-medium ${
                activeTab === 'requests'
                  ? 'bg-primary-500 text-white'
                  : 'bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300'
              }`}
            >
              Solicitudes ({pendingReceived.length})
            </button>
            <button
              onClick={() => setActiveTab('search')}
              className={`px-4 py-2 rounded-lg font-medium ${
                activeTab === 'search'
                  ? 'bg-primary-500 text-white'
                  : 'bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300'
              }`}
            >
              Buscar
            </button>
          </div>

          {/* Content */}
          {isLoading ? (
            <div className="flex justify-center py-8">
              <Spinner />
            </div>
          ) : activeTab === 'friends' ? (
            <div className="space-y-3">
              {friends.length === 0 ? (
                <p className="text-center text-gray-500 dark:text-gray-400 py-8">
                  No tienes amigos aun. Busca usuarios para agregar.
                </p>
              ) : (
                friends.map((friend) => (
                  <div
                    key={friend.id}
                    className="flex items-center justify-between p-4 bg-gray-50 dark:bg-gray-700 rounded-lg"
                  >
                    <div className="flex items-center gap-3">
                      <Avatar src={friend.avatarUrl} name={friend.fullName} isOnline={friend.isOnline} />
                      <div>
                        <p className="font-medium text-gray-900 dark:text-white">{friend.fullName}</p>
                        <p className="text-sm text-gray-500 dark:text-gray-400">
                          {friend.isOnline ? 'En linea' : formatLastSeen(friend.lastSeen)}
                        </p>
                      </div>
                    </div>
                    <div className="flex gap-2">
                      <Button size="sm" onClick={() => handleStartChat(friend.id)}>
                        Chatear
                      </Button>
                      <Button size="sm" variant="danger" onClick={() => removeFriend(friend.id)}>
                        Eliminar
                      </Button>
                    </div>
                  </div>
                ))
              )}
            </div>
          ) : activeTab === 'requests' ? (
            <div className="space-y-3">
              {pendingReceived.length === 0 ? (
                <p className="text-center text-gray-500 dark:text-gray-400 py-8">
                  No tienes solicitudes pendientes.
                </p>
              ) : (
                pendingReceived.map((request) => (
                  <div
                    key={request.friendshipId}
                    className="flex items-center justify-between p-4 bg-gray-50 dark:bg-gray-700 rounded-lg"
                  >
                    <div className="flex items-center gap-3">
                      <Avatar src={request.avatarUrl} name={request.fullName} />
                      <div>
                        <p className="font-medium text-gray-900 dark:text-white">{request.fullName}</p>
                        <p className="text-sm text-gray-500 dark:text-gray-400">@{request.username}</p>
                      </div>
                    </div>
                    <div className="flex gap-2">
                      <button
                        onClick={() => acceptRequest(request.userId)}
                        className="p-2 bg-green-500 text-white rounded-full hover:bg-green-600"
                      >
                        <CheckIcon className="w-5 h-5" />
                      </button>
                      <button
                        onClick={() => declineRequest(request.userId)}
                        className="p-2 bg-red-500 text-white rounded-full hover:bg-red-600"
                      >
                        <XMarkIcon className="w-5 h-5" />
                      </button>
                    </div>
                  </div>
                ))
              )}
            </div>
          ) : (
            <div className="space-y-4">
              <div className="flex gap-2">
                <Input
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                  placeholder="Buscar por nombre o usuario..."
                  onKeyPress={(e) => e.key === 'Enter' && handleSearch()}
                />
                <Button onClick={handleSearch} isLoading={isSearching}>
                  <MagnifyingGlassIcon className="w-5 h-5" />
                </Button>
              </div>

              <div className="space-y-3">
                {searchResults.map((user) => (
                  <div
                    key={user.id}
                    className="flex items-center justify-between p-4 bg-gray-50 dark:bg-gray-700 rounded-lg"
                  >
                    <div className="flex items-center gap-3">
                      <Avatar src={user.avatarUrl} name={user.fullName} />
                      <div>
                        <p className="font-medium text-gray-900 dark:text-white">{user.fullName}</p>
                        <p className="text-sm text-gray-500 dark:text-gray-400">@{user.username}</p>
                      </div>
                    </div>
                    <Button size="sm" onClick={() => sendRequest(user.id)}>
                      <UserPlusIcon className="w-5 h-5 mr-1" />
                      Agregar
                    </Button>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
