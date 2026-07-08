export const ROUTES = {
  HOME: "/",
  DASHBOARD: "/dashboard",
  CONTESTS: "/contests",
  CONTEST_DETAILS: (id: string) => `/dashboard/contest/${id}`,
  PROFILE: "/profile",
  BOOKMARKS: "/bookmarks",
  ANALYTICS: "/analytics",
  LOGIN: "/auth/login",
  REGISTER: "/auth/register",
} as const;
