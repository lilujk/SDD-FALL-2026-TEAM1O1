"use client";

import { useEffect, useState } from "react";
import { useRouter, useParams } from "next/navigation";
import { getSession, getResource, getUserFolderContents, addResourceToFolder } from "../../../lib/api.js";
import AccountNavBar from "@/components/AccountNavBar";
import ResourceListing from "@/components/ResourceListing";
import ResourceTag, { type ResourceTagProps } from "@/components/ResourceTag";
import { getResourceDisplayTags } from "@/app/lib/resourceTags";

import ErrorBanner from "@/components/ErrorBanner";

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
};

// Displays the resources saved into a particular folder so the user can revisit them.
export default function FolderContents() {
  const router = useRouter();

  const [error, setError] = useState("");
  const [checkingSession, setCheckingSession] = useState(true);
  const [resources, setResources] = useState<Resource[]>([]);

  const [refreshFolder, setRefreshFolder] = useState(0);

  const { folderNumber } = useParams<{ folderNumber: string }>();
  const [folderTitle, setFolderTitle] = useState("");

  const [currentUserId, setCurrentUserId] = useState<string>();
  const [removingResourceId, setRemovingResourceId] =
  useState<number | string | null>(null);

  // On page load, fetch the resources that this user has saved to this folder.
  useEffect(() => {
   let cancelled = false;

   async function loadFolder() {
      try {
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

         setCurrentUserId(userId);

         const folderNumberValue = Number(folderNumber);
         if (!Number.isInteger(folderNumberValue) || folderNumberValue < 0) {
            setError("We couldn't find that folder. Please try again with a different folder.");
         return;
         }

         const { data: folder } = await getUserFolderContents(
         userId,
         folderNumberValue
         );

         // The list of all resources that were fetched as being part of this folder.
         const loadedResources = await Promise.all(
         (folder.contents as number[]).map(async (resourceId) => {
            try {
               const { data: resource } = await getResource(resourceId);
               const displayTags = await getResourceDisplayTags(resource);

               return {
               ...resource,
               id: resource.id ?? resource.Id ?? resourceId,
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
         );

         if (!cancelled) {
         setFolderTitle(folder.title);
         setResources(
            // Making sure that there are no nulls.
            loadedResources.filter(
               (resource): resource is Resource => resource !== null
            )
         );
         }
      } catch {
         if (!cancelled) {
            setError("We couldn't load this folder's resources. Please refresh the page and try again.");
         }
      } finally {
         if (!cancelled) setCheckingSession(false);
      }
   }

   void loadFolder();

   return () => {
      cancelled = true;
   };
   }, [folderNumber, router, refreshFolder]);

   // Responsible for unsaving a resource, if the unsave button (to the right of it) is clicked.
   async function handleUnsave(resourceId: number | string) {
      if (!currentUserId || removingResourceId !== null) return;

      setRemovingResourceId(resourceId);
      setError("");

      try {
         await addResourceToFolder(
            currentUserId,
            Number(folderNumber),
            resourceId
         );

         setRefreshFolder((current) => current + 1);
      } catch {
         setError("We couldn't remove this resource from the folder. Please try again.");
      } finally {
         setRemovingResourceId(null);
      }
   }

  if (checkingSession) return null;

  return (
    <div className="flex flex-row">
      <AccountNavBar />

      <div className="ml-3">
         <div className="flex flex-row gap-3 ml-5">
            <img src="/folder.png" alt="" className="h-8 w-8 object-contain mt-0.5" />
            <h1 className="text-black text-3xl mb-2"> {folderTitle === "Saved Resources" || !folderTitle
               ? "Uncategorized Saved Resources"
               : folderTitle} </h1>
         </div>
         <div className="ml-5 mb-5 border border-black w-225 min-h-[18.75rem] p-2 flex flex-col gap-2">
          {error && (
            <div className="mx-4 mb-3">
               <ErrorBanner message={error} />
            </div>
         )}

          {/* If the user hasn't yet viewed any resources, display this message */}
          {!error && resources.length === 0 && (
            <p className="text-black">You haven't saved any resources to this folder yet.</p>
          )}

          {/* Display each resource in the folder */}
          {resources.map((resource) => {
            const tags = resource.displayTags ?? [];

            {/* Use resource listing cards to display the saved resources */}
            return (
               <div key={resource.id} className="flex items-center gap-3">
                  <div className="min-w-0 flex-1">
                     <ResourceListing
                     title={resource.title}
                     description={resource.description}
                     tags={resource.displayTags ?? []}
                     link={`/individual-resource/${resource.id}`}
                     />
                  </div>

                  <button
                     type="button"
                     onClick={() => void handleUnsave(resource.id)}
                     disabled={removingResourceId === resource.id}
                     aria-label={`Remove ${resource.title} from this folder`}
                     className="mr-5 flex h-10 w-10 shrink-0 items-center justify-center rounded-full border border-gray-300 hover:bg-gray-100 cursor-pointer disabled:opacity-50"                  >
                     <img
                     src="/bookmark-x.png"
                     alt=""
                     className="h-6 w-6 object-contain"
                     />
                  </button>
               </div>
               );
          })}
        </div>
      </div>
    </div>
  );
}