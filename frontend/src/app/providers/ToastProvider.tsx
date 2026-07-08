import { Toaster } from "react-hot-toast";
import { useTheme } from "./ThemeProvider";

export function ToastProvider() {
  const { theme } = useTheme();

  return (
    <Toaster
      position="bottom-right"
      toastOptions={{
        className: "bg-background text-foreground border border-border shadow-md",
        style: {
          background: theme === "dark" ? "hsl(var(--card))" : "hsl(var(--background))",
          color: theme === "dark" ? "hsl(var(--card-foreground))" : "hsl(var(--foreground))",
        },
      }}
    />
  );
}
