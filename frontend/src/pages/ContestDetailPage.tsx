import { useParams, Link } from "react-router-dom";
import { motion } from "framer-motion";
import {
  ArrowLeft,
  ExternalLink,
  Calendar,
  Clock,
  Globe,
} from "lucide-react";
import { useContest } from "@/features/contests/hooks/useContest";
import { ContestCountdown } from "@/features/contests/components/ContestCountdown";
import { PageContainer } from "@/components/layout/PageContainer";
import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { Skeleton } from "@/components/ui/Skeleton";
import { ErrorState } from "@/components/ui/ErrorState";
import { ROUTES } from "@/constants/routes";
import type { ContestStatus, Platform } from "@/features/contests/types";
import { cn } from "@/lib/utils";

// ─── Helpers ─────────────────────────────────────────────────────────────────

function formatDateTime(iso: string) {
  return new Intl.DateTimeFormat("en-US", {
    weekday: "long",
    year: "numeric",
    month: "long",
    day: "numeric",
    hour: "numeric",
    minute: "2-digit",
    timeZoneName: "short",
  }).format(new Date(iso));
}

function formatDuration(minutes: number) {
  if (minutes < 60) return `${minutes} minutes`;
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return m > 0 ? `${h}h ${m}m` : `${h} hour${h !== 1 ? "s" : ""}`;
}

const STATUS_VARIANT: Record<ContestStatus, "default" | "destructive" | "secondary"> = {
  UPCOMING: "default",
  LIVE: "destructive",
  FINISHED: "secondary",
};

const PLATFORM_COLORS: Record<Platform, string> = {
  LEETCODE: "text-yellow-500",
  CODEFORCES: "text-blue-500",
  CODECHEF: "text-orange-500",
  ATCODER: "text-gray-400",
  HACKERRANK: "text-green-500",
  HACKEREARTH: "text-violet-500",
};

// ─── Loading skeleton ─────────────────────────────────────────────────────────

function ContestDetailSkeleton() {
  return (
    <PageContainer>
      <Skeleton className="h-5 w-28" />
      <div className="mt-6 space-y-4">
        <Skeleton className="h-10 w-3/4" />
        <div className="flex gap-3">
          <Skeleton className="h-6 w-20 rounded-full" />
          <Skeleton className="h-6 w-28 rounded-full" />
        </div>
        <Skeleton className="h-40 w-full rounded-xl" />
        <div className="grid gap-4 sm:grid-cols-2">
          <Skeleton className="h-24 rounded-xl" />
          <Skeleton className="h-24 rounded-xl" />
          <Skeleton className="h-24 rounded-xl" />
          <Skeleton className="h-24 rounded-xl" />
        </div>
        <Skeleton className="h-12 w-48 rounded-lg" />
      </div>
    </PageContainer>
  );
}

// ─── Metadata card ────────────────────────────────────────────────────────────

function MetaCard({
  icon,
  label,
  value,
}: {
  icon: React.ReactNode;
  label: string;
  value: string;
}) {
  return (
    <div className="flex items-start gap-4 rounded-xl border border-border bg-card p-5">
      <div className="mt-0.5 flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-primary/10 text-primary">
        {icon}
      </div>
      <div className="min-w-0">
        <p className="text-xs font-medium uppercase tracking-wider text-muted-foreground">{label}</p>
        <p className="mt-1 break-words text-sm font-semibold text-foreground">{value}</p>
      </div>
    </div>
  );
}

// ─── Main page ────────────────────────────────────────────────────────────────

const fadeUp = {
  hidden: { opacity: 0, y: 16 },
  visible: (i: number) => ({
    opacity: 1,
    y: 0,
    transition: { duration: 0.4, delay: i * 0.08 },
  }),
};

export default function ContestDetailPage() {
  const { id } = useParams<{ id: string }>();
  const { data: contest, isLoading, isError, error, refetch } = useContest(id);

  // ── Loading state
  if (isLoading) return <ContestDetailSkeleton />;

  // ── Error / Not found
  if (isError) {
    const is404 =
      error instanceof Error && error.message.toLowerCase().includes("404");
    return (
      <PageContainer>
        <Link
          to={ROUTES.DASHBOARD}
          className="inline-flex items-center gap-1.5 text-sm text-muted-foreground hover:text-foreground transition-colors"
        >
          <ArrowLeft className="h-4 w-4" /> Back to Dashboard
        </Link>
        <ErrorState
          title={is404 ? "Contest not found" : "Failed to load contest"}
          description={
            is404
              ? "The contest you're looking for doesn't exist or has been removed."
              : error instanceof Error
              ? error.message
              : "An unexpected error occurred."
          }
          onRetry={is404 ? undefined : () => refetch()}
        />
      </PageContainer>
    );
  }

  if (!contest) return null;

  return (
    <PageContainer>
      {/* Back link */}
      <motion.div custom={0} initial="hidden" animate="visible" variants={fadeUp}>
        <Link
          to={ROUTES.DASHBOARD}
          className="inline-flex items-center gap-1.5 text-sm text-muted-foreground hover:text-foreground transition-colors"
        >
          <ArrowLeft className="h-4 w-4" /> Back to Dashboard
        </Link>
      </motion.div>

      {/* Title + badges */}
      <motion.div custom={1} initial="hidden" animate="visible" variants={fadeUp} className="space-y-3">
        <div className="flex flex-wrap items-center gap-3">
          <Badge variant={STATUS_VARIANT[contest.status]}>
            {contest.status}
          </Badge>
          <span className={cn("text-xs font-bold uppercase tracking-widest", PLATFORM_COLORS[contest.platform])}>
            {contest.platform}
          </span>
        </div>
        <h1 className="text-3xl font-extrabold tracking-tight sm:text-4xl">
          {contest.title}
        </h1>
      </motion.div>

      {/* Countdown */}
      <motion.div custom={2} initial="hidden" animate="visible" variants={fadeUp}>
        <ContestCountdown contest={contest} />
      </motion.div>

      {/* Metadata grid */}
      <motion.div
        custom={3}
        initial="hidden"
        animate="visible"
        variants={fadeUp}
        className="grid gap-4 sm:grid-cols-2"
      >
        <MetaCard
          icon={<Calendar className="h-4 w-4" />}
          label="Start Time"
          value={formatDateTime(contest.startTime)}
        />
        <MetaCard
          icon={<Calendar className="h-4 w-4" />}
          label="End Time"
          value={formatDateTime(contest.endTime)}
        />
        <MetaCard
          icon={<Clock className="h-4 w-4" />}
          label="Duration"
          value={formatDuration(contest.durationMinutes)}
        />
        <MetaCard
          icon={<Globe className="h-4 w-4" />}
          label="Platform"
          value={contest.platform}
        />
      </motion.div>

      {/* CTA */}
      <motion.div custom={4} initial="hidden" animate="visible" variants={fadeUp}>
        <Button
          size="lg"
          className="gap-2"
          onClick={() => window.open(contest.contestUrl, "_blank", "noopener,noreferrer")}
        >
          <ExternalLink className="h-5 w-5" />
          Open Contest
        </Button>
      </motion.div>

      {/* Footer meta */}
      <motion.p
        custom={5}
        initial="hidden"
        animate="visible"
        variants={fadeUp}
        className="text-xs text-muted-foreground"
      >
        Last updated: {formatDateTime(contest.updatedAt)}
      </motion.p>
    </PageContainer>
  );
}
