import { Link } from "react-router-dom";
import React from "react";
import { motion } from "framer-motion";
import type { Contest } from "../types";
import { Card, CardHeader, CardTitle, CardContent, CardFooter } from "@/components/ui/Card";
import { Badge } from "@/components/ui/Badge";
import { Button } from "@/components/ui/Button";
import { ExternalLink, Calendar, Clock } from "lucide-react";
import { ROUTES } from "@/constants/routes";

function formatDate(dateString: string) {
  const date = new Date(dateString);
  return new Intl.DateTimeFormat("en-US", {
    month: "short",
    day: "numeric",
    hour: "numeric",
    minute: "2-digit",
  }).format(date);
}

function formatDuration(minutes: number) {
  if (minutes < 60) return `${minutes}m`;
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  return mins > 0 ? `${hours}h ${mins}m` : `${hours}h`;
}

interface ContestCardProps {
  contest: Contest;
}

export const ContestCard = React.memo(function ContestCard({ contest, index }: ContestCardProps & { index?: number }) {
  const getStatusColor = (status: string) => {
    switch (status) {
      case "LIVE": return "destructive";
      case "UPCOMING": return "default";
      case "FINISHED": return "secondary";
      default: return "outline";
    }
  };

  const getPlatformColor = (platform: string) => {
    switch (platform) {
      case "LEETCODE": return "text-yellow-500";
      case "CODEFORCES": return "text-blue-500";
      case "CODECHEF": return "text-orange-500";
      case "ATCODER": return "text-gray-500";
      default: return "text-primary";
    }
  };

  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3, delay: (index ?? 0) * 0.05 }}
      className="h-full"
    >
      <Card className="flex flex-col h-full hover:shadow-md transition-shadow">
      <CardHeader className="pb-3 gap-2">
        <div className="flex items-start justify-between">
          <Badge variant={getStatusColor(contest.status) as any}>
            {contest.status}
          </Badge>
          <span className={`text-xs font-bold uppercase tracking-wider ${getPlatformColor(contest.platform)}`}>
            {contest.platform}
          </span>
        </div>
        <CardTitle className="text-xl line-clamp-2 leading-tight">
          <Link
            to={ROUTES.CONTEST_DETAILS(String(contest.id))}
            className="hover:text-primary transition-colors"
          >
            {contest.title}
          </Link>
        </CardTitle>
      </CardHeader>
      
      <CardContent className="flex-1 space-y-3 pb-4">
        <div className="flex items-center text-sm text-muted-foreground">
          <Calendar className="mr-2 h-4 w-4" />
          <span>{formatDate(contest.startTime)}</span>
        </div>
        <div className="flex items-center text-sm text-muted-foreground">
          <Clock className="mr-2 h-4 w-4" />
          <span>{formatDuration(contest.durationMinutes)}</span>
        </div>
      </CardContent>

      <CardFooter className="pt-0">
        <Button 
          variant="outline" 
          className="w-full gap-2" 
          onClick={() => window.open(contest.contestUrl, "_blank")}
        >
          <ExternalLink className="h-4 w-4" />
          View Contest
        </Button>
      </CardFooter>
    </Card>
    </motion.div>
  );
});
