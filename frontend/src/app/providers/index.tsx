import { ReactNode } from "react";
import { ThemeProvider } from "./ThemeProvider";
import { QueryProvider } from "./QueryProvider";
import { ToastProvider } from "./ToastProvider";
import { ErrorBoundary } from "../ErrorBoundary";

export function AppProviders({ children }: { children: ReactNode }) {
  return (
    <ErrorBoundary>
      <ThemeProvider defaultTheme="system" storageKey="cph-theme">
        <QueryProvider>
          {children}
          <ToastProvider />
        </QueryProvider>
      </ThemeProvider>
    </ErrorBoundary>
  );
}
