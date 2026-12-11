"use client"

import { useEffect, useRef, useState, type FormEvent} from "react";
import { useRouter } from "next/navigation";
import { postLogout, getSession, getResource, getUserResources, getValidatedResource, postValidatedResource} from "../../lib/api.js";
import AccountNavBar from "@/components/AccountNavBar";
import ResourceListing from "@/components/ResourceListing";
import ResourceTag, { type ResourceTagProps } from "@/components/ResourceTag";
import { getResourceDisplayTags } from "@/app/lib/resourceTags";
import Link from 'next/link';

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
  price?: string | null;
  warnings?: ResourceTagProps[] | null;
  displayTags?: ResourceTagProps[];
};

// This page helps a user keep track of and manage any resources they have personally shared.
export default function YourResources() {
  const router = useRouter();

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [checkingSession, setCheckingSession] = useState(true);
  const [resources, setResources] = useState<Resource[]>([]);
  const [validatedResources, setValidatedResources] = useState<Record<string, boolean>>({});

  // Some variables for handling the resource link checks.
   const [dialogResourceId, setDialogResourceId] = useState<number | string | null>(null);
   const [validating, setValidating] = useState(false);
   const [dialogError, setDialogError] = useState("");
   const dialogRef = useRef<HTMLDialogElement>(null);

   // Dialog is used to provide context to the user for the resource link checks.
   const openDialog = (id: number | string) => {
      setDialogError("");
      setDialogResourceId(id);
      dialogRef.current?.showModal();
   };

   // The dialog gives the user the option to close without action (not validating).
   const closeDialog = () => {
   if (validating) return;
   dialogRef.current?.close();
   };

   // This handles the validation by sending a post request if a resource is validated.
   const handleValidate = async (e: FormEvent<HTMLFormElement>) => {
      e.preventDefault();
      if (dialogResourceId === null) return;
      setValidating(true);
      setDialogError("");

      try {
         await postValidatedResource(dialogResourceId);
         setValidatedResources((prev) => ({
            ...prev,
            [String(dialogResourceId)]: true,
         }));
         setValidating(false);
         dialogRef.current?.close();
      } catch (err) {
         setDialogError("We couldn't validate this resource link. Please try again.");
         setValidating(false);
      }
   };

   // This function is used to check/verify that a user is signed in.
  const checkSession = async (): Promise<{ session: boolean; userId?: string }> => {
    try {
      const { data } = await getSession();
      return { session: data.session === true, userId: data.userId };
    } catch {
      return { session: false };
    }
  };

  useEffect(() => {
   let cancelled = false;

   (async () => {
      try {
         // Ensures the user is logged in.
         const { session, userId } = await checkSession();
         if (cancelled) return;

         if (!session) {
         router.replace("/account-management/login");
         return;
         }

         if (!userId) {
         setError("Please sign in.");
         return;
         }

         const { data: resourceIds } = await getUserResources(userId);
         const fetchedResources = await Promise.all(
            resourceIds.map(async (id: number | string) => {
               const { data } = await getResource(id);

               return {
                  ...data,
                  id: data.id ?? id,
                  displayTags: await getResourceDisplayTags(data),
               };
            })
         );

         // Fetches all resources produced by the given user and populates the variable.
         if (!cancelled) {
            setResources(fetchedResources);

            const validatedResourcesTemp: Record<string, boolean> = {};
            await Promise.all(
               fetchedResources.map(async (resource: Resource) => {
                  const { data } = await getValidatedResource(resource.id);
                  validatedResourcesTemp[String(resource.id)] = data.validateLink;
               })
            );

            if (!cancelled) setValidatedResources(validatedResourcesTemp);
         }
      } catch (err) {
         if (!cancelled) {
            setError("We couldn't load your shared resources. Please refresh the page and try again.");
         }
      } finally {
         if (!cancelled) setCheckingSession(false);
      }
   })();

   return () => {
      cancelled = true;
   };
   }, [router]);

  // Ensures the session is loaded before the page.
  if (checkingSession) return null;

  return (
    <div className="flex flex-row">
      <AccountNavBar />
      <div className="ml-3">
         <h1 className="text-black text-3xl ml-5 mb-2">Your Shared Resources</h1>

         {error && (
         <div className="ml-5 mb-3">
            <ErrorBanner message={error} />
         </div>
         )}
         
        <div className="ml-5 mb-5 border border-black w-225 min-h-[18.75rem] p-2 flex flex-col gap-2">
            {resources.map((resource) => {
            const tags = resource.displayTags ?? [];

            return (
            <div
               key={resource.id}
               className={`relative flex items-center gap-3 ${
                  validatedResources[String(resource.id)] === false ? "bg-yellow-200 border-yellow-600" : ""
               }`}
            >
               {validatedResources[String(resource.id)] === false && (
                  <button
                     type="button"
                     onClick={() => openDialog(resource.id)}
                     aria-label={`Validate ${resource.title}`}
                     className="absolute top-1 right-1 z-10 flex h-6 w-6 items-center justify-center rounded-full border border-yellow-600 bg-yellow-100 text-sm font-bold text-yellow-800 hover:bg-yellow-300"
                  >
                     !
                  </button>
               )}

               <div className="min-w-0 flex-1">
                  <ResourceListing
                  title={resource.title}
                  description={resource.description}
                  tags={tags}
                  link={`/individual-resource/${resource.id}`}
                  />
               </div>

               <Link
                  href={`/account/your-resources/edit-resource/${resource.id}`}
                  aria-label={`Edit ${resource.title}`}
                  className="flex h-10 w-10 mr-5 shrink-0 items-center justify-center rounded-full border border-gray-300 hover:bg-gray-100"
               >
                  <img src="/pencil.png" alt="" className="h-5 w-5 object-contain" />
               </Link>
            </div>
            );
            })}
        </div>
      </div>
      <dialog
         ref={dialogRef}
         aria-labelledby="validate-dialog-text"
         onClose={() => {
            setDialogResourceId(null);
            setDialogError("");
         }}
         onCancel={(e) => {
            // Block Escape while a request is in flight.
            if (validating) e.preventDefault();
         }}
         onClick={(e) => {
            // Clicks on the backdrop land on the <dialog> itself.
            if (e.target === e.currentTarget) closeDialog();
         }}
         className="m-auto w-96 rounded-lg bg-white p-0 shadow-xl backdrop:bg-black/50"
      >
         <form onSubmit={handleValidate} className="relative p-6">
            <button
               type="button"
               onClick={closeDialog}
               aria-label="Close dialog"
               className="absolute top-2 right-3 text-xl leading-none text-gray-500 hover:text-black"
            >
               ×
            </button>

            <p id="validate-dialog-text" className="mt-2 mb-4 text-black">
               This resource link has not been validated in 6 months. Click here to validate.
            </p>

            {dialogError && (
               <div className="mx-4 my-4">
                  <ErrorBanner message={dialogError} />
               </div>
            )}

            <button
               type="submit"
               disabled={validating}
               className="rounded bg-yellow-400 px-4 py-2 font-medium text-black hover:bg-yellow-500 disabled:opacity-50"
            >
               {validating ? "Validating..." : "Validate"}
            </button>
         </form>
         </dialog>
    </div>
  );
}