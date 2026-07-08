import { useContests } from "../hooks/useContests";
import { useContestFilters } from "../hooks/useContestFilters";
import { ContestCard } from "./ContestCard";
import { Skeleton } from "@/components/ui/Skeleton";
import { EmptyState } from "@/components/ui/EmptyState";
import { ErrorState } from "@/components/ui/ErrorState";
import { Trophy } from "lucide-react";
import { 
  Pagination, 
  PaginationContent, 
  PaginationItem, 
  PaginationNext, 
  PaginationPrevious 
} from "@/components/ui/Pagination";

export function ContestList() {
  const { filters, setFilter } = useContestFilters();
  const { data, isLoading, isError, error, refetch, isPlaceholderData } = useContests(filters);

  if (isLoading && !isPlaceholderData) {
    return (
      <div className="grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
        {Array.from({ length: 8 }).map((_, i) => (
          <div key={i} className="flex flex-col space-y-3">
            <Skeleton className="h-32 w-full rounded-xl" />
            <Skeleton className="h-4 w-3/4" />
            <Skeleton className="h-4 w-1/2" />
          </div>
        ))}
      </div>
    );
  }

  if (isError) {
    return (
      <ErrorState 
        title="Failed to load contests"
        description={error instanceof Error ? error.message : "An unknown error occurred while fetching contests."}
        onRetry={() => refetch()}
      />
    );
  }

  const contests = data?.content || [];
  const totalPages = data?.totalPages || 0;
  const currentPage = data?.pageable?.pageNumber || 0;

  if (contests.length === 0) {
    return (
      <EmptyState
        title="No contests found"
        description="Try adjusting your search or filter criteria."
        icon={<Trophy className="h-10 w-10 text-muted-foreground" />}
      />
    );
  }

  return (
    <div className="space-y-8">
      <div className={`grid grid-cols-1 gap-6 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 transition-opacity duration-200 ${isPlaceholderData ? 'opacity-50' : 'opacity-100'}`}>
        {contests.map((contest, index) => (
          <ContestCard key={contest.id} contest={contest} index={index} />
        ))}
      </div>

      {totalPages > 1 && (
        <Pagination className="pt-4">
          <PaginationContent>
            <PaginationItem>
              <PaginationPrevious 
                href="#"
                onClick={(e) => {
                  e.preventDefault();
                  if (currentPage > 0) setFilter("page", currentPage - 1);
                }}
                className={currentPage === 0 ? "pointer-events-none opacity-50" : ""}
              />
            </PaginationItem>
            <PaginationItem>
              <span className="text-sm px-4">
                Page {currentPage + 1} of {totalPages}
              </span>
            </PaginationItem>
            <PaginationItem>
              <PaginationNext 
                href="#"
                onClick={(e) => {
                  e.preventDefault();
                  if (currentPage < totalPages - 1) setFilter("page", currentPage + 1);
                }}
                className={currentPage >= totalPages - 1 ? "pointer-events-none opacity-50" : ""}
              />
            </PaginationItem>
          </PaginationContent>
        </Pagination>
      )}
    </div>
  );
}
