import { useQuery } from "@tanstack/react-query";
import { ContestService } from "../services/contest.service";
import type { ContestFilterRequest } from "../types";
import { QUERY_KEYS } from "@/constants/queryKeys";

export function useContests(filters?: ContestFilterRequest) {
  return useQuery({
    queryKey: [QUERY_KEYS.CONTESTS, filters],
    queryFn: () => ContestService.getContests(filters),
    // Keep previous data while fetching new page for smooth pagination
    placeholderData: (previousData) => previousData,
    staleTime: 60 * 1000, // 1 minute
    gcTime: 5 * 60 * 1000, // 5 minutes
  });
}
