/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,ts,jsx,tsx}"],
  theme: {
    extend: {
      colors: {
        brand: {
          400: "#38BDF8",
          500: "#1E90FF",
          600: "#2563EB",
          700: "#1D4ED8"
        },
        ink: {
          950: "#05070B",
          900: "#0A0D14",
          850: "#0E121B",
          800: "#131A26"
        }
      },
      fontFamily: {
        sans: ["Inter", "system-ui", "sans-serif"],
        display: ["Montserrat", "Inter", "system-ui", "sans-serif"]
      },
      boxShadow: {
        glow: "0 0 32px rgb(37 99 235 / 0.22)",
        card: "0 18px 60px rgb(0 0 0 / 0.28)"
      },
      backgroundImage: {
        "blue-glow": "radial-gradient(ellipse at top, rgb(30 144 255 / 0.15), transparent 58%)"
      }
    }
  },
  plugins: []
};
