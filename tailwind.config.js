/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        bitfunds: {
          dark: '#0F172A',
          muted: '#64748B',
          lightMuted: '#94A3B8',
          border: '#E2E8F0',
          card: '#FFFFFF',
          bg: '#F8FAFC',
          skyLight: '#F0F9FF',
          skyHero: '#E0F2FE',
          accentBlue: '#2563EB',
          accentOrange: '#F97316',
          accentPurple: '#8B5CF6',
          accentTeal: '#06B6D4',
          accentPink: '#EC4899',
          cryptoGreen: '#10B981',
          cryptoGreenLight: '#D1FAE5',
          cryptoRed: '#EF4444',
          cryptoRedLight: '#FEE2E2',
        }
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'BlinkMacSystemFont', 'Segoe UI', 'Roboto', 'sans-serif'],
      },
      boxShadow: {
        'soft': '0 4px 20px -2px rgba(15, 23, 42, 0.05)',
        'float': '0 10px 30px -4px rgba(15, 23, 42, 0.08)',
      }
    },
  },
  plugins: [],
}
