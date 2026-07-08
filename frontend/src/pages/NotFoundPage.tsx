import { Link } from "react-router-dom";
import { ArrowLeft } from "lucide-react";
import { ROUTES } from "@/constants/routes";
import { Button } from "@/components/ui/Button";

export default function NotFoundPage() {
  return (
    <div className="flex h-screen w-full flex-col items-center justify-center bg-background text-center">
      <h1 className="mb-4 text-9xl font-extrabold text-primary">404</h1>
      <h2 className="mb-6 text-3xl font-bold tracking-tight text-foreground">Page Not Found</h2>
      <p className="mb-8 max-w-md text-muted-foreground">
        Oops! The page you're looking for doesn't exist or has been moved.
      </p>
      <Link to={ROUTES.HOME}>
        <Button size="lg" className="gap-2">
          <ArrowLeft className="h-4 w-4" />
          Back to Home
        </Button>
      </Link>
    </div>
  );
}
