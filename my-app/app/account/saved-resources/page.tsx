"use client"

import { useEffect, useState, type FormEvent} from "react";
import { useRouter } from "next/navigation";
import { postLogout, getSession, getUser, getUserFolders } from "../../lib/api.js";
import AccountNavBar from "@/components/AccountNavBar";

import ErrorBanner from "@/components/ErrorBanner";

type UserFolder = {
  title: string;
  folderNumber: number;
};

// The central page for all of a users saved resources - displays active folders.
// User will select one to see its corresponding saved resources.
export default function SavedResources() {
  const router = useRouter();

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [checkingSession, setCheckingSession] = useState(true);
  
  const [folders, setFolders] = useState<UserFolder[]>([]);

  // This function is used to check/verify that a user is signed in.
  const checkSession = async (): Promise<{ session: boolean; userId?: string }> => {
    try {
      const { data } = await getSession();
      return { session: data.session === true, userId: data.userId };
    } catch {
      return { session: false };
    }
  };

  // On page load, verify the user is signed in, and fetch their folders.
  useEffect(() => {
    let cancelled = false;

    (async () => {
      const { session, userId } = await checkSession();
      if (cancelled) return;

      if (!session) {
        router.replace("/account-management/login");
        return;
      }

      if (!userId) {
        setError("Please sign in.");
        setCheckingSession(false);
        return;
      }
      
      try {
        const { data } = await getUser(userId);
        const { data: folderData } = await getUserFolders(userId);

        if (cancelled) return;

        console.log(data);
        setFolders(folderData.folders ?? []);
      } catch {
        if (cancelled) return;
        setError("We couldn't load your account folders. Please refresh the page and try again.");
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
        <div className="ml-5 mb-5 border border-black w-225 h-auto">
            {/* Resource history is a special type of folder - this one has a hardcoded link */}
            <a className="flex flex-row gap-5 items-center mb-5 border-1 border-black border-solid m-5 p-5" href="./resource-history">
               <img src="/history.png" className="h-8 w-8 object-contain"></img>
               <p className="text-black">Resource History</p>
            </a>
            {error && (
            <div className="ml-5 mb-3">
              <ErrorBanner message={error} />
            </div>
            )}

            {folders.map((folder) => (
              <a
                key={`${folder.title}-${folder.folderNumber}`}
                className="flex flex-row gap-5 items-center mb-5 border border-black border-solid m-5 p-5"
                href={`/account/saved-resources/${folder.folderNumber}`}
              >
                <img src="/folder.png" alt="" className="h-8 w-8 object-contain" />
                <p className="text-black">
                  {folder.title === "Saved Resources"
                    ? "Uncategorized Saved Resources"
                    : folder.title}
                </p>
              </a>
            ))}
        </div>
      </div>
    </div>
  );
}