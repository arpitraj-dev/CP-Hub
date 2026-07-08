import { createBrowserRouter } from "react-router-dom";
import { PageLayout } from "@/components/layout/PageLayout";
import LandingPage from "@/pages/LandingPage";
import NotFoundPage from "@/pages/NotFoundPage";
import DashboardPage from "@/pages/DashboardPage";
import ContestDetailPage from "@/pages/ContestDetailPage";

export const router = createBrowserRouter([
  {
    path: "/",
    element: <PageLayout />,
    errorElement: <NotFoundPage />,
    children: [
      {
        index: true,
        element: <LandingPage />,
      },
      {
        path: "dashboard",
        element: <DashboardPage />,
      },
      {
        path: "dashboard/contest/:id",
        element: <ContestDetailPage />,
      },
      // Future routes placeholder:
      // {
      //   path: "dashboard",
      //   element: <DashboardPage />,
      //   children: [
      //     { path: "contest/:id", element: <ContestPage /> }
      //   ]
      // },
      // { path: "profile", element: <ProfilePage /> },
      // { path: "bookmarks", element: <BookmarksPage /> },
      // { path: "analytics", element: <AnalyticsPage /> },
      // { path: "auth/*", element: <AuthRoutes /> },
    ],
  },
]);
