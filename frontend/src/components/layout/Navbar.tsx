import { Link } from "react-router-dom";
import { Menu, User } from "lucide-react";
import { ROUTES } from "@/constants/routes";
import { useTheme } from "@/app/providers/ThemeProvider";

interface NavbarProps {
  onMenuClick: () => void;
}

export function Navbar({ onMenuClick }: NavbarProps) {
  const { theme, setTheme } = useTheme();

  return (
    <header className="sticky top-0 z-40 w-full border-b border-border bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60">
      <div className="container flex h-16 items-center px-4">
        <button
          className="mr-4 inline-flex items-center justify-center rounded-md p-2 text-muted-foreground hover:bg-muted hover:text-foreground md:hidden"
          onClick={onMenuClick}
        >
          <Menu className="h-5 w-5" />
          <span className="sr-only">Toggle Menu</span>
        </button>
        
        <div className="flex items-center gap-2 font-bold text-lg mr-4">
          <Link to={ROUTES.HOME} className="flex items-center gap-2">
            <span className="hidden sm:inline-block">CP Hub</span>
          </Link>
        </div>

        <nav className="flex flex-1 items-center space-x-6 text-sm font-medium">
          <Link to={ROUTES.DASHBOARD} className="transition-colors hover:text-foreground/80 text-foreground/60">
            Dashboard
          </Link>
          <Link to={ROUTES.CONTESTS} className="transition-colors hover:text-foreground/80 text-foreground/60 hidden sm:inline-block">
            Contests
          </Link>
        </nav>

        <div className="flex items-center gap-4">
          <button
            onClick={() => setTheme(theme === "dark" ? "light" : "dark")}
            className="p-2 rounded-md hover:bg-muted"
          >
            {theme === "dark" ? "🌙" : "☀️"}
          </button>
          
          <Link
            to={ROUTES.LOGIN}
            className="inline-flex items-center justify-center rounded-md text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-ring bg-primary text-primary-foreground shadow hover:bg-primary/90 h-9 px-4 py-2"
          >
            <User className="mr-2 h-4 w-4" />
            Login
          </Link>
        </div>
      </div>
    </header>
  );
}
