import { useState, useEffect } from "react";
import { useContestFilters } from "../hooks/useContestFilters";
import type { ContestFilterRequest } from "../types";
import { SearchBar } from "@/components/ui/SearchBar";
import { useDebounce } from "@/hooks/useDebounce";

const SELECT_CLASS =
  "h-9 rounded-md border border-input bg-background px-3 py-1 text-sm text-foreground shadow-sm ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-1 focus-visible:ring-ring disabled:cursor-not-allowed disabled:opacity-50";

export function ContestFilters() {
  const { filters, setFilter, setFilters } = useContestFilters();

  // Local state gives instant feedback; debounced value drives the URL update
  const [searchValue, setSearchValue] = useState(filters.title || "");
  const debouncedSearch = useDebounce(searchValue, 400);

  // Push debounced search to URL
  useEffect(() => {
    if (debouncedSearch !== (filters.title || "")) {
      setFilter("title", debouncedSearch);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [debouncedSearch]);

  // Keep local input in sync when the URL changes externally (e.g. browser back)
  useEffect(() => {
    setSearchValue(filters.title || "");
  }, [filters.title]);

  return (
    <div className="flex flex-col gap-4 md:flex-row md:items-center justify-between mb-8">
      {/* Search */}
      <div className="flex-1 w-full max-w-sm">
        <SearchBar
          value={searchValue}
          onChange={(e) => setSearchValue(e.target.value)}
          placeholder="Search contests..."
        />
      </div>

      <div className="flex flex-wrap items-center gap-3 w-full md:w-auto">
        {/* Platform filter */}
        <select
          className={SELECT_CLASS}
          value={filters.platform || ""}
          onChange={(e) => setFilter("platform", e.target.value)}
          aria-label="Filter by platform"
        >
          <option value="">All Platforms</option>
          <option value="LEETCODE">LeetCode</option>
          <option value="CODEFORCES">Codeforces</option>
          <option value="CODECHEF">CodeChef</option>
          <option value="ATCODER">AtCoder</option>
          <option value="HACKERRANK">HackerRank</option>
          <option value="HACKEREARTH">HackerEarth</option>
        </select>

        {/* Status filter */}
        <select
          className={SELECT_CLASS}
          value={filters.status || ""}
          onChange={(e) => setFilter("status", e.target.value)}
          aria-label="Filter by status"
        >
          <option value="">All Statuses</option>
          <option value="UPCOMING">Upcoming</option>
          <option value="LIVE">Live</option>
          <option value="FINISHED">Finished</option>
        </select>

        {/* Sort — uses batch update to avoid two separate history entries */}
        <select
          className={SELECT_CLASS}
          value={`${filters.sortBy ?? "startTime"}-${filters.sortDir ?? "asc"}`}
          onChange={(e) => {
            const [by, dir] = e.target.value.split("-");
            setFilters({ sortBy: by as ContestFilterRequest["sortBy"], sortDir: dir as ContestFilterRequest["sortDir"] });
          }}
          aria-label="Sort contests"
        >
          <option value="startTime-asc">Start Time ↑</option>
          <option value="startTime-desc">Start Time ↓</option>
          <option value="durationMinutes-asc">Duration ↑ (Shortest)</option>
          <option value="durationMinutes-desc">Duration ↓ (Longest)</option>
          <option value="title-asc">Title A–Z</option>
          <option value="title-desc">Title Z–A</option>
        </select>
      </div>
    </div>
  );
}
