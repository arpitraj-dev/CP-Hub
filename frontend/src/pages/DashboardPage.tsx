import { PageContainer } from "@/components/layout/PageContainer";
import { H2, Muted } from "@/components/ui/Typography";
import { ContestList } from "@/features/contests/components/ContestList";
import { ContestFilters } from "@/features/contests/components/ContestFilters";

export default function DashboardPage() {
  return (
    <PageContainer>
      <div className="flex flex-col space-y-2 mb-6">
        <H2>Dashboard</H2>
        <Muted>Overview of your upcoming and live contests.</Muted>
      </div>
      
      <ContestFilters />
      <ContestList />
    </PageContainer>
  );
}
