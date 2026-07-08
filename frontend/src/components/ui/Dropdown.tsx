import * as React from "react"
import { cn } from "@/lib/utils"

export function Dropdown({ children }: { children: React.ReactNode }) {
  const [isOpen, setIsOpen] = React.useState(false);
  const containerRef = React.useRef<HTMLDivElement>(null);

  React.useEffect(() => {
    function handleClickOutside(event: MouseEvent) {
      if (containerRef.current && !containerRef.current.contains(event.target as Node)) {
        setIsOpen(false);
      }
    }
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  return (
    <div className="relative inline-block text-left" ref={containerRef}>
      {React.Children.map(children, child => {
        if (React.isValidElement(child)) {
          return React.cloneElement(child as React.ReactElement<any>, { isOpen, setIsOpen });
        }
        return child;
      })}
    </div>
  );
}

export function DropdownTrigger({ children, isOpen, setIsOpen, className }: any) {
  return (
    <button
      onClick={() => setIsOpen(!isOpen)}
      className={cn("inline-flex items-center justify-center rounded-md text-sm font-medium transition-colors focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-ring disabled:pointer-events-none disabled:opacity-50", className)}
    >
      {children}
    </button>
  );
}

export function DropdownMenu({ children, isOpen, className }: any) {
  if (!isOpen) return null;
  return (
    <div className={cn("absolute right-0 z-50 mt-2 w-56 origin-top-right rounded-md bg-popover text-popover-foreground shadow-md ring-1 ring-black ring-opacity-5 focus:outline-none", className)}>
      <div className="py-1" role="none">
        {children}
      </div>
    </div>
  );
}

export function DropdownItem({ children, onClick, className }: any) {
  return (
    <button
      onClick={onClick}
      className={cn("block w-full px-4 py-2 text-left text-sm hover:bg-accent hover:text-accent-foreground", className)}
    >
      {children}
    </button>
  );
}
