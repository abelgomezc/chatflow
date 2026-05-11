import { create } from 'zustand';

type Theme = 'claro' | 'oscuro' | 'sistema';

interface ThemeState {
  theme: Theme;
  setTheme: (theme: Theme) => void;
  initializeTheme: (userTheme: string) => void;
}

const applyTheme = (theme: Theme) => {
  const root = document.documentElement;

  if (theme === 'sistema') {
    const isDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
    root.classList.toggle('dark', isDark);
  } else {
    root.classList.toggle('dark', theme === 'oscuro');
  }
};

export const useThemeStore = create<ThemeState>((set) => ({
  theme: 'claro',

  setTheme: (theme) => {
    applyTheme(theme);
    set({ theme });
  },

  initializeTheme: (userTheme) => {
    const theme = (userTheme as Theme) || 'claro';
    applyTheme(theme);
    set({ theme });
  },
}));

// Listen for system theme changes
if (typeof window !== 'undefined') {
  window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
    const currentTheme = useThemeStore.getState().theme;
    if (currentTheme === 'sistema') {
      document.documentElement.classList.toggle('dark', e.matches);
    }
  });
}
