/**
 * Miqyas Dynamic CSS-Variables Theme Provider
 * Supports 4 curated professional color palettes across Dark (default) and elevated Light modes,
 * persisted automatically in localStorage.
 */

export type PaletteId =
  | 'royal-emerald'
  | 'royal-sapphire'
  | 'obsidian-amber'
  | 'modern-indigo';

export type ThemeMode = 'dark' | 'light';

export interface PaletteDefinition {
  id: PaletteId;
  nameAr: string;
  nameEn: string;
  dark: {
    primary: string;
    onPrimary: string;
    primarySoft: string;
    accent: string;
    accentSoft: string;
    ambientGlow: string;
  };
  light: {
    primary: string;
    onPrimary: string;
    primarySoft: string;
    accent: string;
    accentSoft: string;
    ambientGlow: string;
  };
}

export const CURATED_PALETTES: readonly PaletteDefinition[] = [
  {
    id: 'royal-emerald',
    nameAr: 'الزمرد الملكي',
    nameEn: 'Royal Emerald',
    dark: {
      primary: '#10B981',
      onPrimary: '#031F16',
      primarySoft: 'rgba(16, 185, 129, 0.12)',
      accent: '#D9B462',
      accentSoft: 'rgba(217, 180, 98, 0.08)',
      ambientGlow: 'rgba(16, 185, 129, 0.07)',
    },
    light: {
      primary: '#059669',
      onPrimary: '#FFFFFF',
      primarySoft: 'rgba(5, 150, 105, 0.10)',
      accent: '#B8923E',
      accentSoft: 'rgba(184, 146, 62, 0.08)',
      ambientGlow: 'rgba(5, 150, 105, 0.05)',
    },
  },
  {
    id: 'royal-sapphire',
    nameAr: 'الياقوت الأزرق',
    nameEn: 'Royal Sapphire',
    dark: {
      primary: '#3B82F6',
      onPrimary: '#06152E',
      primarySoft: 'rgba(59, 130, 246, 0.12)',
      accent: '#D9B462',
      accentSoft: 'rgba(217, 180, 98, 0.08)',
      ambientGlow: 'rgba(59, 130, 246, 0.07)',
    },
    light: {
      primary: '#2563EB',
      onPrimary: '#FFFFFF',
      primarySoft: 'rgba(37, 99, 235, 0.10)',
      accent: '#B8923E',
      accentSoft: 'rgba(184, 146, 62, 0.08)',
      ambientGlow: 'rgba(37, 99, 235, 0.05)',
    },
  },
  {
    id: 'obsidian-amber',
    nameAr: 'العنبر الذهبي',
    nameEn: 'Obsidian Amber',
    dark: {
      primary: '#D9B462',
      onPrimary: '#1A1203',
      primarySoft: 'rgba(217, 180, 98, 0.12)',
      accent: '#10B981',
      accentSoft: 'rgba(16, 185, 129, 0.08)',
      ambientGlow: 'rgba(217, 180, 98, 0.07)',
    },
    light: {
      primary: '#B8923E',
      onPrimary: '#FFFFFF',
      primarySoft: 'rgba(184, 146, 62, 0.10)',
      accent: '#059669',
      accentSoft: 'rgba(5, 150, 105, 0.08)',
      ambientGlow: 'rgba(184, 146, 62, 0.05)',
    },
  },
  {
    id: 'modern-indigo',
    nameAr: 'النيلي العصري',
    nameEn: 'Modern Indigo',
    dark: {
      primary: '#6366F1',
      onPrimary: '#FFFFFF',
      primarySoft: 'rgba(99, 102, 241, 0.12)',
      accent: '#D9B462',
      accentSoft: 'rgba(217, 180, 98, 0.08)',
      ambientGlow: 'rgba(99, 102, 241, 0.07)',
    },
    light: {
      primary: '#4F46E5',
      onPrimary: '#FFFFFF',
      primarySoft: 'rgba(79, 70, 229, 0.10)',
      accent: '#B8923E',
      accentSoft: 'rgba(184, 146, 62, 0.08)',
      ambientGlow: 'rgba(79, 70, 229, 0.05)',
    },
  },
] as const;

export interface ThemeState {
  palette: PaletteId;
  mode: ThemeMode;
}

type ThemeListener = (state: ThemeState) => void;

const PALETTE_STORAGE_KEY = 'miqyas_color_palette';
const MODE_STORAGE_KEY = 'miqyas_theme_mode';

const BASE_TOKENS = {
  dark: {
    bg: '#06080C',
    surface: '#0E1219',
    surfaceElevated: '#151B26',
    border: 'rgba(255, 255, 255, 0.05)',
    topHighlight: 'rgba(255, 255, 255, 0.06)',
    textPrimary: '#F4F7FA',
    textSecondary: '#8492A6',
    warning: '#D9B462',
    danger: '#E55353',
    dangerSoft: 'rgba(229, 83, 83, 0.11)',
    cardShadow: 'none',
  },
  light: {
    bg: '#F6F7F9',
    surface: '#FFFFFF',
    surfaceElevated: '#EDF1F5',
    border: 'rgba(14, 18, 25, 0.06)',
    topHighlight: 'rgba(255, 255, 255, 0.8)',
    textPrimary: '#0C1017',
    textSecondary: '#566375',
    warning: '#B8923E',
    danger: '#DC2626',
    dangerSoft: 'rgba(220, 38, 38, 0.10)',
    cardShadow: '0 2px 10px rgba(14, 18, 25, 0.04)',
  },
} as const;

class MiqyasThemeProvider {
  private state: ThemeState;
  private listeners = new Set<ThemeListener>();

  constructor() {
    this.state = {
      palette: this.loadPersistedPalette(),
      mode: this.loadPersistedMode(),
    };
    this.applyCssVariables();
  }

  private loadPersistedPalette(): PaletteId {
    try {
      if (typeof window === 'undefined' || !window.localStorage) return 'royal-emerald';
      const saved = window.localStorage.getItem(PALETTE_STORAGE_KEY) as PaletteId | null;
      return CURATED_PALETTES.some((p) => p.id === saved) ? saved! : 'royal-emerald';
    } catch {
      return 'royal-emerald';
    }
  }

  private loadPersistedMode(): ThemeMode {
    try {
      if (typeof window === 'undefined' || !window.localStorage) return 'dark';
      const saved = window.localStorage.getItem(MODE_STORAGE_KEY);
      return saved === 'light' ? 'light' : 'dark';
    } catch {
      return 'dark';
    }
  }

  public getState(): ThemeState {
    return { ...this.state };
  }

  public setPalette(palette: PaletteId): void {
    if (!CURATED_PALETTES.some((p) => p.id === palette)) return;
    this.state = { ...this.state, palette };
    try {
      if (typeof window !== 'undefined' && window.localStorage) {
        window.localStorage.setItem(PALETTE_STORAGE_KEY, palette);
      }
    } catch {
      // Ignore storage restrictions
    }
    this.applyCssVariables();
    this.notify();
  }

  public setMode(mode: ThemeMode): void {
    this.state = { ...this.state, mode };
    try {
      if (typeof window !== 'undefined' && window.localStorage) {
        window.localStorage.setItem(MODE_STORAGE_KEY, mode);
      }
    } catch {
      // Ignore storage restrictions
    }
    this.applyCssVariables();
    this.notify();
  }

  public toggleMode(): ThemeMode {
    const next: ThemeMode = this.state.mode === 'dark' ? 'light' : 'dark';
    this.setMode(next);
    return next;
  }

  public subscribe(listener: ThemeListener): () => void {
    this.listeners.add(listener);
    listener(this.getState());
    return () => {
      this.listeners.delete(listener);
    };
  }

  public applyCssVariables(): void {
    if (typeof document === 'undefined') return;
    const root = document.documentElement;
    const base = BASE_TOKENS[this.state.mode];
    const paletteDef =
      CURATED_PALETTES.find((p) => p.id === this.state.palette) ?? CURATED_PALETTES[0];
    const accentSet = paletteDef[this.state.mode];

    root.setAttribute('data-theme', this.state.mode);
    root.setAttribute('data-palette', this.state.palette);
    root.classList.toggle('dark', this.state.mode === 'dark');

    const vars: Record<string, string> = {
      '--miqyas-bg': base.bg,
      '--miqyas-surface': base.surface,
      '--miqyas-surface-elevated': base.surfaceElevated,
      '--miqyas-border': base.border,
      '--miqyas-top-highlight': base.topHighlight,
      '--miqyas-text-primary': base.textPrimary,
      '--miqyas-text-secondary': base.textSecondary,
      '--miqyas-warning': base.warning,
      '--miqyas-danger': base.danger,
      '--miqyas-danger-soft': base.dangerSoft,
      '--miqyas-card-shadow': base.cardShadow,
      '--miqyas-primary': accentSet.primary,
      '--miqyas-on-primary': accentSet.onPrimary,
      '--miqyas-primary-soft': accentSet.primarySoft,
      '--miqyas-accent': accentSet.accent,
      '--miqyas-accent-soft': accentSet.accentSoft,
      '--miqyas-ambient-glow': accentSet.ambientGlow,
    };

    for (const [key, value] of Object.entries(vars)) {
      root.style.setProperty(key, value);
    }
  }

  private notify(): void {
    const snapshot = this.getState();
    this.listeners.forEach((listener) => listener(snapshot));
  }
}

export const themeProvider = new MiqyasThemeProvider();

export const getThemeState = (): ThemeState => themeProvider.getState();
export const setColorPalette = (palette: PaletteId): void =>
  themeProvider.setPalette(palette);
export const setThemeMode = (mode: ThemeMode): void => themeProvider.setMode(mode);
export const toggleThemeMode = (): ThemeMode => themeProvider.toggleMode();
export const subscribeTheme = (listener: ThemeListener): (() => void) =>
  themeProvider.subscribe(listener);
