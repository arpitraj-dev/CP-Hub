import { api } from "@/services/api";
import type { ApiResponse, Page } from "@/types/api";
import type { Contest, ContestFilterRequest } from "../types";

export const ContestService = {
  /**
   * Fetch a paginated list of contests with optional filtering and sorting.
   */
  async getContests(params?: ContestFilterRequest): Promise<Page<Contest>> {
    const response = await api.get<ApiResponse<Page<Contest>>>("/v1/contests", {
      params,
    });
    return response.data.data;
  },

  /**
   * Fetch a single contest by its ID.
   */
  async getContestById(id: number | string): Promise<Contest> {
    const response = await api.get<ApiResponse<Contest>>(`/v1/contests/${id}`);
    return response.data.data;
  },
};
