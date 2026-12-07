/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,jsx,ts,tsx}'],
  theme: {
    extend: {
      colors: {
        brand: {
          50: '#f4f2ff',
          100: '#ebe6ff',
          200: '#d8ceff',
          300: '#bca7ff',
          400: '#9b75ff',
          500: '#7655E8',
          600: '#643fd9',
          700: '#552fc0',
          800: '#47289d',
          900: '#3b237f',
        },
        surface: '#F8F9FC',
        navy: {
          700: '#334155',
          800: '#1E293B',
          900: '#0F172A',
        },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'BlinkMacSystemFont', 'Segoe UI', 'Roboto', 'sans-serif'],
      },
      boxShadow: {
        card: '0 1px 3px 0 rgba(15, 23, 42, 0.05), 0 1px 2px -1px rgba(15, 23, 42, 0.04)',
        'card-hover': '0 10px 25px -5px rgba(118, 85, 232, 0.08), 0 4px 10px -4px rgba(15, 23, 42, 0.06)',
      },
    },
  },
  plugins: [],
};
