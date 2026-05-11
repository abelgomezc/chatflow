import { useState, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import toast from 'react-hot-toast';
import {
  ChatBubbleLeftRightIcon,
  UserGroupIcon,
  Cog6ToothIcon,
  ArrowRightOnRectangleIcon,
  UserCircleIcon,
  SwatchIcon,
  KeyIcon,
  SunIcon,
  MoonIcon,
  ComputerDesktopIcon,
  CameraIcon,
} from '@heroicons/react/24/outline';
import { Avatar } from '@/components/ui/Avatar';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { useAuth } from '@/hooks/useAuth';
import { useAuthStore } from '@/store/authStore';
import { useThemeStore } from '@/store/themeStore';
import { userApi } from '@/api/users';

const profileSchema = z.object({
  fullName: z.string().min(2, 'Minimo 2 caracteres').max(100, 'Maximo 100 caracteres'),
  bio: z.string().max(200, 'Maximo 200 caracteres').optional(),
  statusMessage: z.string().max(100, 'Maximo 100 caracteres').optional(),
});

type ProfileForm = z.infer<typeof profileSchema>;

export function SettingsPage() {
  const navigate = useNavigate();
  const { user, logout } = useAuth();
  const { setUser } = useAuthStore();
  const { theme, setTheme } = useThemeStore();
  const [activeSection, setActiveSection] = useState<'profile' | 'preferences' | 'account'>('profile');
  const [isUploading, setIsUploading] = useState(false);
  const fileInputRef = useRef<HTMLInputElement>(null);

  const {
    register,
    handleSubmit,
    watch,
    formState: { errors, isDirty },
  } = useForm<ProfileForm>({
    resolver: zodResolver(profileSchema),
    defaultValues: {
      fullName: user?.fullName || '',
      bio: user?.bio || '',
      statusMessage: user?.statusMessage || '',
    },
  });

  const bioLength = watch('bio')?.length || 0;

  const onSubmitProfile = async (data: ProfileForm) => {
    try {
      const updated = await userApi.updateProfile(data);
      setUser(updated);
      toast.success('Perfil actualizado correctamente');
    } catch {
      toast.error('Error al actualizar el perfil');
    }
  };

  const handleAvatarChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setIsUploading(true);
    try {
      const { avatarUrl } = await userApi.updateAvatar(file);
      if (user) {
        setUser({ ...user, avatarUrl });
      }
      toast.success('Foto de perfil actualizada');
    } catch {
      toast.error('Error al subir la imagen');
    } finally {
      setIsUploading(false);
    }
  };

  const handleThemeChange = async (newTheme: 'claro' | 'oscuro' | 'sistema') => {
    setTheme(newTheme);
    try {
      await userApi.updateSettings({ theme: newTheme });
    } catch {
      toast.error('Error al guardar preferencia de tema');
    }
  };

  const handleNotificationToggle = async (enabled: boolean) => {
    try {
      await userApi.updateSettings({ notificationsEnabled: enabled });
      if (user) {
        setUser({ ...user, notificationsEnabled: enabled });
      }
    } catch {
      toast.error('Error al guardar preferencia');
    }
  };

  const handleSoundToggle = async (enabled: boolean) => {
    try {
      await userApi.updateSettings({ soundEnabled: enabled });
      if (user) {
        setUser({ ...user, soundEnabled: enabled });
      }
    } catch {
      toast.error('Error al guardar preferencia');
    }
  };

  const navItems = [
    { icon: ChatBubbleLeftRightIcon, label: 'Chats', onClick: () => navigate('/chat') },
    { icon: UserGroupIcon, label: 'Amigos', onClick: () => navigate('/friends') },
    { icon: Cog6ToothIcon, label: 'Configuracion', active: true, onClick: () => {} },
  ];

  const themeOptions = [
    { value: 'claro', label: 'Claro', icon: SunIcon },
    { value: 'oscuro', label: 'Oscuro', icon: MoonIcon },
    { value: 'sistema', label: 'Sistema', icon: ComputerDesktopIcon },
  ] as const;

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

      {/* Settings Menu */}
      <div className="w-64 bg-white dark:bg-gray-800 border-r border-gray-200 dark:border-gray-700">
        <div className="p-6">
          <h1 className="text-xl font-bold text-gray-900 dark:text-white">Configuracion</h1>
        </div>

        <nav className="px-4 space-y-1">
          <button
            onClick={() => setActiveSection('profile')}
            className={`w-full flex items-center gap-3 px-4 py-3 rounded-lg text-left ${
              activeSection === 'profile'
                ? 'bg-primary-50 dark:bg-primary-900/20 text-primary-600 dark:text-primary-400'
                : 'text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-700'
            }`}
          >
            <UserCircleIcon className="w-5 h-5" />
            Mi Perfil
          </button>
          <button
            onClick={() => setActiveSection('preferences')}
            className={`w-full flex items-center gap-3 px-4 py-3 rounded-lg text-left ${
              activeSection === 'preferences'
                ? 'bg-primary-50 dark:bg-primary-900/20 text-primary-600 dark:text-primary-400'
                : 'text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-700'
            }`}
          >
            <SwatchIcon className="w-5 h-5" />
            Preferencias
          </button>
          <button
            onClick={() => setActiveSection('account')}
            className={`w-full flex items-center gap-3 px-4 py-3 rounded-lg text-left ${
              activeSection === 'account'
                ? 'bg-primary-50 dark:bg-primary-900/20 text-primary-600 dark:text-primary-400'
                : 'text-gray-700 dark:text-gray-300 hover:bg-gray-100 dark:hover:bg-gray-700'
            }`}
          >
            <KeyIcon className="w-5 h-5" />
            Cuenta
          </button>
        </nav>
      </div>

      {/* Content */}
      <div className="flex-1 overflow-y-auto p-8">
        <div className="max-w-2xl">
          {activeSection === 'profile' && (
            <div className="space-y-8">
              <h2 className="text-2xl font-semibold text-gray-900 dark:text-white">Mi Perfil</h2>

              {/* Avatar */}
              <div className="flex flex-col items-center">
                <div className="relative group">
                  <Avatar src={user?.avatarUrl} name={user?.fullName || ''} size="xl" />
                  <button
                    onClick={() => fileInputRef.current?.click()}
                    disabled={isUploading}
                    className="absolute inset-0 flex items-center justify-center bg-black/50 rounded-full opacity-0 group-hover:opacity-100 transition-opacity"
                  >
                    <CameraIcon className="w-8 h-8 text-white" />
                  </button>
                </div>
                <input
                  ref={fileInputRef}
                  type="file"
                  accept="image/jpeg,image/png,image/gif,image/webp"
                  onChange={handleAvatarChange}
                  className="hidden"
                />
                <p className="mt-2 text-sm text-gray-500 dark:text-gray-400">
                  Click para cambiar foto
                </p>
              </div>

              {/* Form */}
              <form onSubmit={handleSubmit(onSubmitProfile)} className="space-y-4">
                <Input
                  label="Nombre completo"
                  error={errors.fullName?.message}
                  {...register('fullName')}
                />

                <Input
                  label="Nombre de usuario"
                  value={user?.username || ''}
                  disabled
                  className="bg-gray-100 dark:bg-gray-700"
                />

                <Input
                  label="Correo electronico"
                  value={user?.email || ''}
                  disabled
                  className="bg-gray-100 dark:bg-gray-700"
                />

                <div>
                  <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                    Biografia
                  </label>
                  <textarea
                    {...register('bio')}
                    rows={3}
                    className="w-full px-3 py-2 border rounded-lg bg-white dark:bg-gray-800 text-gray-900 dark:text-gray-100 border-gray-300 dark:border-gray-600 focus:outline-none focus:ring-2 focus:ring-primary-500"
                    placeholder="Cuentanos sobre ti..."
                  />
                  <p className={`text-sm ${bioLength > 180 ? 'text-red-500' : 'text-gray-400'}`}>
                    {bioLength}/200
                  </p>
                </div>

                <Input
                  label="Mensaje de estado"
                  placeholder="Disponible, En reunion..."
                  error={errors.statusMessage?.message}
                  {...register('statusMessage')}
                />

                <Button type="submit" disabled={!isDirty}>
                  Guardar cambios
                </Button>
              </form>
            </div>
          )}

          {activeSection === 'preferences' && (
            <div className="space-y-8">
              <h2 className="text-2xl font-semibold text-gray-900 dark:text-white">Preferencias</h2>

              {/* Theme */}
              <div>
                <h3 className="text-lg font-medium text-gray-900 dark:text-white mb-4">
                  Tema de la aplicacion
                </h3>
                <div className="grid grid-cols-3 gap-4">
                  {themeOptions.map((option) => (
                    <button
                      key={option.value}
                      onClick={() => handleThemeChange(option.value)}
                      className={`p-4 rounded-lg border-2 text-center transition-colors ${
                        theme === option.value
                          ? 'border-primary-500 bg-primary-50 dark:bg-primary-900/20'
                          : 'border-gray-200 dark:border-gray-700 hover:border-gray-300 dark:hover:border-gray-600'
                      }`}
                    >
                      <option.icon className={`w-8 h-8 mx-auto ${
                        theme === option.value ? 'text-primary-500' : 'text-gray-400'
                      }`} />
                      <p className="mt-2 font-medium text-gray-900 dark:text-white">
                        {option.label}
                      </p>
                    </button>
                  ))}
                </div>
              </div>

              {/* Notifications */}
              <div>
                <h3 className="text-lg font-medium text-gray-900 dark:text-white mb-4">
                  Notificaciones
                </h3>
                <div className="space-y-4">
                  <div className="flex items-center justify-between">
                    <div>
                      <p className="font-medium text-gray-900 dark:text-white">
                        Notificaciones de mensajes
                      </p>
                      <p className="text-sm text-gray-500 dark:text-gray-400">
                        Recibir notificaciones cuando lleguen mensajes nuevos
                      </p>
                    </div>
                    <button
                      onClick={() => handleNotificationToggle(!user?.notificationsEnabled)}
                      className={`relative w-12 h-6 rounded-full transition-colors ${
                        user?.notificationsEnabled ? 'bg-primary-500' : 'bg-gray-300 dark:bg-gray-600'
                      }`}
                    >
                      <span
                        className={`absolute top-1 left-1 w-4 h-4 bg-white rounded-full transition-transform ${
                          user?.notificationsEnabled ? 'translate-x-6' : ''
                        }`}
                      />
                    </button>
                  </div>

                  <div className="flex items-center justify-between">
                    <div>
                      <p className="font-medium text-gray-900 dark:text-white">
                        Sonido de mensajes
                      </p>
                      <p className="text-sm text-gray-500 dark:text-gray-400">
                        Reproducir sonido al recibir un mensaje
                      </p>
                    </div>
                    <button
                      onClick={() => handleSoundToggle(!user?.soundEnabled)}
                      className={`relative w-12 h-6 rounded-full transition-colors ${
                        user?.soundEnabled ? 'bg-primary-500' : 'bg-gray-300 dark:bg-gray-600'
                      }`}
                    >
                      <span
                        className={`absolute top-1 left-1 w-4 h-4 bg-white rounded-full transition-transform ${
                          user?.soundEnabled ? 'translate-x-6' : ''
                        }`}
                      />
                    </button>
                  </div>
                </div>
              </div>
            </div>
          )}

          {activeSection === 'account' && (
            <div className="space-y-8">
              <h2 className="text-2xl font-semibold text-gray-900 dark:text-white">Cuenta</h2>

              <div className="space-y-4">
                <div className="flex items-center gap-3">
                  <span className="text-gray-500 dark:text-gray-400">Correo:</span>
                  <span className="text-gray-900 dark:text-white">{user?.email}</span>
                </div>

                <div className="flex items-center gap-3">
                  <span className="text-gray-500 dark:text-gray-400">Miembro desde:</span>
                  <span className="text-gray-900 dark:text-white">
                    {user?.createdAt
                      ? new Date(user.createdAt).toLocaleDateString('es', {
                          day: 'numeric',
                          month: 'long',
                          year: 'numeric',
                        })
                      : '-'}
                  </span>
                </div>
              </div>

              <hr className="border-gray-200 dark:border-gray-700" />

              <Button variant="danger" onClick={logout}>
                Cerrar sesion
              </Button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
