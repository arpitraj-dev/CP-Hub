import { Suspense, lazy } from "react";
import { motion } from "framer-motion";
import { ArrowRight, Trophy, Code2, Globe } from "lucide-react";
import { Link } from "react-router-dom";
import { ROUTES } from "@/constants/routes";
import { Button } from "@/components/ui/Button";
import { Container } from "@/components/layout/Container";
import { Section } from "@/components/layout/Section";

// Lazy load the 3D scene to prioritize main thread for UI
const HeroScene = lazy(() => 
  import("@/components/3d/HeroScene").then(m => ({ default: m.HeroScene }))
);

const fadeIn = {
  hidden: { opacity: 0, y: 20 },
  visible: { opacity: 1, y: 0, transition: { duration: 0.6 } }
};

const staggerContainer = {
  hidden: { opacity: 0 },
  visible: {
    opacity: 1,
    transition: {
      staggerChildren: 0.2
    }
  }
};

export default function LandingPage() {
  return (
    <div className="flex flex-col w-full relative">
      {/* Hero Section */}
      <section className="relative flex min-h-[90vh] items-center justify-center overflow-hidden">
        <Suspense fallback={<div className="absolute inset-0 bg-background" />}>
          <HeroScene />
        </Suspense>
        
        <Container className="relative z-10 text-center">
          <motion.div
            initial="hidden"
            animate="visible"
            variants={staggerContainer}
            className="mx-auto max-w-3xl space-y-8"
          >
            <motion.h1 
              variants={fadeIn}
              className="text-4xl font-extrabold tracking-tight sm:text-5xl md:text-6xl lg:text-7xl text-white drop-shadow-lg"
            >
              Master Your Next <br className="hidden sm:block" />
              <span className="text-primary">Coding Contest</span>
            </motion.h1>
            
            <motion.p 
              variants={fadeIn}
              className="mx-auto max-w-2xl text-lg text-gray-300 sm:text-xl drop-shadow"
            >
              The ultimate hub for competitive programming. Aggregate contests, track your performance, and elevate your skills all in one place.
            </motion.p>
            
            <motion.div 
              variants={fadeIn}
              className="flex flex-col items-center justify-center gap-4 sm:flex-row"
            >
              <Link to={ROUTES.DASHBOARD}>
                <Button size="lg" className="w-full sm:w-auto h-12 px-8 text-base font-semibold">
                  Get Started
                  <ArrowRight className="ml-2 h-5 w-5" />
                </Button>
              </Link>
              <Link to={ROUTES.CONTESTS}>
                <Button size="lg" variant="outline" className="w-full sm:w-auto h-12 px-8 text-base font-semibold border-gray-600 text-gray-200 hover:bg-gray-800">
                  View Contests
                </Button>
              </Link>
            </motion.div>
          </motion.div>
        </Container>
      </section>

      {/* Features Section */}
      <Section className="bg-muted/50 border-t border-border">
        <Container>
          <div className="mb-12 text-center">
            <h2 className="text-3xl font-bold tracking-tight sm:text-4xl">Why Choose CP Hub?</h2>
            <p className="mt-4 text-lg text-muted-foreground">Everything you need to stay ahead of the curve.</p>
          </div>
          
          <div className="grid gap-8 md:grid-cols-3">
            {[
              {
                icon: <Globe className="h-10 w-10 text-primary" />,
                title: "Global Aggregation",
                description: "Real-time updates from Codeforces, LeetCode, CodeChef, and AtCoder."
              },
              {
                icon: <Trophy className="h-10 w-10 text-primary" />,
                title: "Track Progress",
                description: "Monitor your ratings, solve counts, and set goals effortlessly."
              },
              {
                icon: <Code2 className="h-10 w-10 text-primary" />,
                title: "Smart Bookmarks",
                description: "Save tricky problems and contests for later review."
              }
            ].map((feature, idx) => (
              <motion.div
                key={idx}
                initial={{ opacity: 0, y: 20 }}
                whileInView={{ opacity: 1, y: 0 }}
                viewport={{ once: true }}
                transition={{ delay: idx * 0.2, duration: 0.5 }}
                className="flex flex-col items-center text-center rounded-2xl bg-card p-8 border border-border shadow-sm hover:shadow-md transition-shadow"
              >
                <div className="mb-4 rounded-full bg-primary/10 p-4">
                  {feature.icon}
                </div>
                <h3 className="mb-2 text-xl font-semibold">{feature.title}</h3>
                <p className="text-muted-foreground">{feature.description}</p>
              </motion.div>
            ))}
          </div>
        </Container>
      </Section>
    </div>
  );
}
