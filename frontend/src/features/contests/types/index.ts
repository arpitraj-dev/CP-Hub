export type Platform =
  | "LEETCODE"
  | "CODEFORCES"
  | "CODECHEF"
  | "ATCODER"
  | "HACKERRANK"
  | "HACKEREARTH";

export type ContestStatus = "UPCOMING" | "LIVE" | "FINISHED";

export interface Contest {
  id: number;
  title: string;
  platform: Platform;
  contestUrl: string;
  startTime: string; // ISO-8601 string from LocalDateTime
  endTime: string;
  durationMinutes: number;
  status: ContestStatus;
  createdAt: string;
  updatedAt: string;
}

export interface ContestFilterRequest {
  title?: string;
  platform?: Platform;
  status?: ContestStatus;
  page?: number;
  size?: number;
  sortBy?: "title" | "platform" | "status" | "startTime" | "endTime" | "durationMinutes";
  sortDir?: "asc" | "desc";
}
