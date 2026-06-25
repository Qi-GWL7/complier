/** @type {import('tailwindcss').Config} */
export default {
  content: [
    './index.html',
    './src/**/*.{vue,js,ts,jsx,tsx}',
  ],
  theme: {
    extend: {
      fontFamily: {
        outfit: ['Outfit', 'sans-serif'],
        mono: ['JetBrains Mono', 'Fira Code', 'monospace'],
      },
      colors: {
        coral: '#ff6b8a',
        electric: '#4da6ff',
        lemon: '#ffd43b',
        mint: '#3dd6a8',
        // Neon Playground palette
        neonBg: '#0d0d1a',
        neonCard: '#1a1a2e',
        neonBorder: 'rgba(255,255,255,0.06)',
        neonText: '#e0e0e0',
        neonMuted: '#999',
        neonDim: '#666',
      },
    },
  },
  safelist: [
    'tracking-[0.25em]',
    'shadow-[0_4px_20px_rgba(255,107,138,0.15)]',
    'shadow-[0_4px_20px_rgba(77,166,255,0.15)]',
    'shadow-[0_4px_20px_rgba(255,212,59,0.15)]',
    'shadow-[0_4px_20px_rgba(61,214,168,0.15)]',
    '-translate-y-[1px]',
    'scale-[0.98]',
    'shadow-[0_0_8px_rgba(255,107,138,0.6)]',
    'shadow-[0_0_8px_rgba(77,166,255,0.6)]',
    'shadow-[0_0_8px_rgba(255,212,59,0.6)]',
    'shadow-[0_0_8px_rgba(61,214,168,0.6)]',
    'shadow-[0_0_20px_rgba(255,107,138,0.4)]',
    'text-[#e0e0e0]',
    'text-[#999]',
    'text-[#666]',
    'bg-neonBg',
    'bg-neonCard',
    'border-neonBorder',
  ],
  plugins: [],
}
