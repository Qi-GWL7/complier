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
        lemon: '#f5d76e',
        mint: '#2ecc71',
      },
    },
  },
  plugins: [],
}
