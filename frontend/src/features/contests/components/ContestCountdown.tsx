import type { Contest } from "../types";
import { useCountdown } from "../hooks/useCountdown";
import { cn } from "@/lib/utils";

interface CountdownProps {
  contest: Contest;
}

function CountdownUnit({ value, label }: { value: number; label: string }) {
  return (
    <div className="flex flex-col items-center gap-1">
      <div className="flex h-16 w-16 items-center justify-center rounded-xl bg-primary/10 border border-primary/20 text-2xl font-bold tabular-nums text-primary">
        {String(value).padStart(2, "0")}
      </div>
      <span className="text-xs text-muted-foreground uppercase tracking-widest">{label}</span>
    </div>
  );
}

export function ContestCountdown({ contest }: CountdownProps) {
  const isUpcoming = contest.status === "UPCOMING";
  const isLive = contest.status === "LIVE";

  // For UPCOMING, count down to start. For LIVE, count down to end.
  const targetDate = isUpcoming ? contest.startTime : contest.endTime;
  const { days, hours, minutes, seconds, isExpired } = useCountdown(targetDate);

  if (contest.status === "FINISHED") {
    return (
      <div className="flex items-center justify-center rounded-xl border border-border bg-muted/40 px-8 py-6">
        <p className="text-muted-foreground font-medium">This contest has ended.</p>
      </div>
    );
  }

  if (isExpired) {
    return (
      <div className="flex items-center justify-center rounded-xl border border-border bg-muted/40 px-8 py-6">
        <p className="text-muted-foreground font-medium animate-pulse">Updating status…</p>
      </div>
    );
  }

  return (
    <div className="rounded-xl border border-border bg-card p-6">
      <p className={cn(
        "mb-4 text-center text-sm font-semibold uppercase tracking-widest",
        isLive ? "text-destructive" : "text-primary"
      )}>
        {isLive ? "⏱ Ends in" : "🚀 Starts in"}
      </p>
      <div className="flex items-center justify-center gap-3">
        {days > 0 && <CountdownUnit value={days} label="days" />}
        <CountdownUnit value={hours} label="hrs" />
        <span className="mb-5 text-2xl font-bold text-muted-foreground">:</span>
        <CountdownUnit value={minutes} label="min" />
        <span className="mb-5 text-2xl font-bold text-muted-foreground">:</span>
        <CountdownUnit value={seconds} label="sec" />
      </div>
    </div>
  );
}
