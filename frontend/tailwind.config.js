/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{vue,js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        isekai: {
          bg: '#12151c',
          surface: '#161a22',
          panel: '#1a1f2e',
          border: '#2a3040',
          text: '#c8cdd8',
          muted: '#8b93a7',
          heading: '#f0f2f7',
          guild: '#7c9cff',
          guildHover: '#93adff',
          wood: '#c4a574',
          code: '#1e2433',
          gold: '#e8c547',
        },
      },
      borderRadius: {
        game: '12px',
      },
      boxShadow: {
        panel: '0 8px 24px rgba(0, 0, 0, 0.35)',
      },
    },
  },
  plugins: [],
}
