import { createTheme, ThemeOptions } from '@mui/material/styles';

const getPalette = (mode: 'light' | 'dark') => ({
  mode,
  primary: {
    main: mode === 'dark' ? '#3b82f6' : '#2563eb', // Indigo / Azure Blue
    light: '#60a5fa',
    dark: '#1d4ed8',
    contrastText: '#ffffff',
  },
  secondary: {
    main: mode === 'dark' ? '#10b981' : '#059669', // Emerald Green
    light: '#34d399',
    dark: '#047857',
    contrastText: '#ffffff',
  },
  background: {
    default: mode === 'dark' ? '#0f172a' : '#f8fafc', // Slate 900 / Slate 50
    paper: mode === 'dark' ? '#1e293b' : '#ffffff',   // Slate 800 / White
  },
  text: {
    primary: mode === 'dark' ? '#f8fafc' : '#0f172a',
    secondary: mode === 'dark' ? '#94a3b8' : '#64748b',
  },
  divider: mode === 'dark' ? 'rgba(255, 255, 255, 0.08)' : 'rgba(0, 0, 0, 0.08)',
  error: {
    main: '#ef4444',
  },
  warning: {
    main: '#f59e0b',
  },
  info: {
    main: '#06b6d4',
  },
  success: {
    main: '#10b981',
  },
});

export const getAppTheme = (mode: 'light' | 'dark') => {
  const palette = getPalette(mode);

  const themeOptions: ThemeOptions = {
    palette,
    typography: {
      fontFamily: [
        'Inter',
        '-apple-system',
        'BlinkMacSystemFont',
        '"Segoe UI"',
        'Roboto',
        'sans-serif',
      ].join(','),
      h1: { fontWeight: 700, fontSize: '2.25rem' },
      h2: { fontWeight: 700, fontSize: '1.875rem' },
      h3: { fontWeight: 600, fontSize: '1.5rem' },
      h4: { fontWeight: 600, fontSize: '1.25rem' },
      h5: { fontWeight: 600, fontSize: '1.125rem' },
      h6: { fontWeight: 600, fontSize: '1rem' },
      button: { textTransform: 'none', fontWeight: 600 },
    },
    shape: {
      borderRadius: 10,
    },
    components: {
      MuiButton: {
        styleOverrides: {
          root: {
            borderRadius: 8,
            boxShadow: 'none',
            padding: '8px 16px',
            '&:hover': {
              boxShadow: '0 4px 12px rgba(0, 0, 0, 0.15)',
            },
          },
        },
      },
      MuiPaper: {
        styleOverrides: {
          root: {
            backgroundImage: 'none',
            boxShadow:
              mode === 'dark'
                ? '0 4px 20px 0 rgba(0,0,0,0.35)'
                : '0 2px 12px 0 rgba(0,0,0,0.05)',
            border: `1px solid ${palette.divider}`,
          },
        },
      },
      MuiTableCell: {
        styleOverrides: {
          head: {
            fontWeight: 600,
            backgroundColor: mode === 'dark' ? '#0f172a' : '#f1f5f9',
          },
        },
      },
    },
  };

  return createTheme(themeOptions);
};
