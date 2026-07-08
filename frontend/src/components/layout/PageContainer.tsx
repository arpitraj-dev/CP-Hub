import { cn } from "@/lib/utils";
import { ReactNode } from "react";

interface PageContainerProps extends React.HTMLAttributes<HTMLDivElement> {
  children: ReactNode;
}

export function PageContainer({ children, className, ...props }: PageContainerProps) {
  return (
    <div className={cn("p-4 md:p-8 flex flex-col gap-6", className)} {...props}>
      {children}
    </div>
  );
}
