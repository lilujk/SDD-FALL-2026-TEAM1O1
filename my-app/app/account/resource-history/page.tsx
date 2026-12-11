"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import {
  getSession,
  getResource,
  getUserResourceHistory,
} from "../../lib/api.js";
import AccountNavBar from "@/components/AccountNavBar";
import ResourceListing from "@/components/ResourceListing";
import ResourceTag, { type ResourceTagProps } from "@/components/ResourceTag";
import { getResourceDisplayTags } from "@/app/lib/resourceTags";

import ErrorBanner from "@/components/ErrorBanner";

type HistoryItem = {
  resourceId: number | string;
  viewed: string;
};

type Resource = {
  id: number | string;
  title: string;
  description: string;
  link: string;
  tags?: Array<number | string> | null;
  medium?: number | null;
  access?: number | null;
  free?: number | null;
  warnings?: ResourceTagProps[] | null;
  price?: string | null;
  displayTags?: ResourceTagProps[];
  viewed: string;
};

// Resource history keeps track of all of the resources a user has viewed recently.
export default function ResourceHistory() {
  const router = useRouter();

  const [error, setError] = useState("");
  const [checkingSession, setCheckingSession] = useState(true);
  const [resources, setResources] = useState<Resource[]>([]);

  // This function is used to format the timestamp of the viewing for each resource.
  function formatViewed(viewed: string) {
    const date = new Date(viewed);

    if (Number.isNaN(date.getTime())) return viewed;

    return new Intl.DateTimeFormat(undefined, {
      month: "short",
      day: "numeric",
      year: "numeric",
      hour: "numeric",
      minute: "2-digit",
    }).format(date);
  }

  // On page load, fetch the resources that this user has viewed recently (top 20 most recent).
  useEffect(() => {
    let cancelled = false;

    (async () => {
      try {
        // Ensure the user is signed in; otherwise, redirect them to log in.
        const { data: sessionData } = await getSession();
        if (cancelled) return;

        if (sessionData.session !== true) {
          router.replace("/account-management/login");
          return;
        }

        const userId = sessionData.userId;
        if (!userId) {
          setError("Please sign in.");
          return;
        }

        // Fetch the user's resource history from the database.
        const { data: historyItems } = await getUserResourceHistory(userId);

        // For each resource retrieved, use the resource id and the viewing time.
        // Skip any resources that have since been deleted.
        const historyResources = (
          await Promise.all(
            (historyItems as HistoryItem[]).map(async (item) => {
              try {
                const { data: resource } = await getResource(item.resourceId);
                const displayTags = await getResourceDisplayTags(resource);

                return {
                  ...resource,
                  id: resource.id ?? item.resourceId,
                  viewed: item.viewed,
                  displayTags,
                };
              } catch (err) {
                const status =
                  typeof err === "object" && err !== null && "response" in err
                    ? (err as { response?: { status?: number } }).response?.status
                    : undefined;

                if (status === 404) return null;
                throw err;
              }
            })
          )
        ).filter((resource): resource is Resource => resource !== null);

        if (!cancelled) setResources(historyResources);
      } catch {
        if (!cancelled) {
          setError("We couldn't load your viewing history. Please refresh the page and try again.");
        }
      } finally {
        if (!cancelled) setCheckingSession(false);
      }
    })();

    return () => {
      cancelled = true;
    };
  }, [router]);

  if (checkingSession) return null;

  return (
    <div className="flex flex-row">
      <AccountNavBar />

      <div className="ml-3">
        <h1 className="text-black text-3xl ml-5 mb-2">Resource History</h1>

        <div className="ml-5 mb-5 border border-black w-225 min-h-[18.75rem] p-2 flex flex-col gap-2">
          {error && (
          <div className="ml-5 mb-3">
            <ErrorBanner message={error} />
          </div>
          )}

          {/* If the user hasn't yet viewed any resources, display this message */}
          {!error && resources.length === 0 && (
            <p className="text-black">You haven't viewed any resources yet.</p>
          )}

          {/* Display each resource from the viewing history - they should be ordered most recent to least */}
          {resources.map((resource) => {
            const tags = resource.displayTags ?? [];

            {/* Use resource listing cards to display the viewing history */}
            return (
              <div key={`${resource.id}-${resource.viewed}`}>
                <p className="text-sm text-gray-600 mb-1">
                  Viewed {formatViewed(resource.viewed)}
                </p>

                <ResourceListing
                  title={resource.title}
                  description={resource.description}
                  tags={resource.displayTags ?? []}
                  link={`/individual-resource/${resource.id}`}
                />
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}