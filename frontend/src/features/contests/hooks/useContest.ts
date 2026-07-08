import { useQuery } from "@tanstack/react-query";
import { ContestService } from "../services/contest.service";
import { QUERY_KEYS } from "@/constants/queryKeys";

export function useContest(id: number | string | undefined) {
  return useQuery({
    queryKey: [QUERY_KEYS.CONTEST_DETAILS, id],
    queryFn: () => {
      if (!id) throw new Error("Contest ID is required");
      return ContestService.getContestById(id);
    },
    enabled: !!id,
    staleTime: 2 * 60 * 1000, // 2 minutes
    gcTime: 10 * 60 * 1000, // 10 minutes
  });
}
