import { useSearchParams } from "react-router-dom";
import type { ContestFilterRequest, Platform, ContestStatus } from "../types";
import { useCallback } from "react";

export function useContestFilters() {
  const [searchParams, setSearchParams] = useSearchParams();

  // Parse all filter state from URL query parameters
  const filters: ContestFilterRequest = {
    title: searchParams.get("title") || undefined,
    platform: (searchParams.get("platform") as Platform) || undefined,
    status: (searchParams.get("status") as ContestStatus) || undefined,
    page: Number(searchParams.get("page")) || 0,
    size: Number(searchParams.get("size")) || 12,
    sortBy: (searchParams.get("sortBy") as ContestFilterRequest["sortBy"]) || "startTime",
    sortDir: (searchParams.get("sortDir") as ContestFilterRequest["sortDir"]) || "asc",
  };

  // Update a single filter key in the URL
  const setFilter = useCallback(
    (key: keyof ContestFilterRequest, value: string | number | undefined) => {
      setSearchParams((prev) => {
        const next = new URLSearchParams(prev);
        if (value === undefined || value === "") {
          next.delete(key);
        } else {
          next.set(key, String(value));
        }
        // Changing any filter/sort resets to page 0
        if (key !== "page") {
          next.delete("page");
        }
        return next;
      });
    },
    [setSearchParams]
  );

  // Batch-update multiple keys in a single history push (avoids double renders)
  const setFilters = useCallback(
    (updates: Partial<Record<keyof ContestFilterRequest, string | number | undefined>>) => {
      setSearchParams((prev) => {
        const next = new URLSearchParams(prev);
        let resetsPage = false;
        for (const [key, value] of Object.entries(updates) as [keyof ContestFilterRequest, string | number | undefined][]) {
          if (value === undefined || value === "") {
            next.delete(key);
          } else {
            next.set(key, String(value));
          }
          if (key !== "page") resetsPage = true;
        }
        if (resetsPage) next.delete("page");
        return next;
      });
    },
    [setSearchParams]
  );

  return { filters, setFilter, setFilters };
}
