import * as React from "react"
import { Search } from "lucide-react"
import { Input, type InputProps } from "./Input"
import { cn } from "@/lib/utils"

export interface SearchBarProps extends InputProps {}

export const SearchBar = React.forwardRef<HTMLInputElement, SearchBarProps>(
  ({ className, ...props }, ref) => {
    return (
      <div className={cn("relative flex w-full items-center", className)}>
        <Search className="absolute left-2.5 h-4 w-4 text-muted-foreground" />
        <Input
          type="search"
          placeholder="Search..."
          className="pl-9"
          ref={ref}
          {...props}
        />
      </div>
    )
  }
)
SearchBar.displayName = "SearchBar"
