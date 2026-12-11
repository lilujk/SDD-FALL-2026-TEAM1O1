"use client"

import { useEffect, useState, type FormEvent} from "react";
import { useRouter } from "next/navigation";
import { postLogout, getSession, getUser } from "../../lib/api.js";
import AccountNavBar from "@/components/AccountNavBar";
import ErrorBanner from "@/components/ErrorBanner";

// This is the central home page for the user profile features.
export default function Account() {
  const router = useRouter();

  const [username, setUsername] = useState("");
  const [bio, setBio] = useState("");
  const [profilePicture, setProfilePicture] = useState("/artsy1.png");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [checkingSession, setCheckingSession] = useState(true);

  // This function is used to check/verify that a user is signed in.
  const checkSession = async (): Promise<{ session: boolean; userId?: string }> => {
    try {
      const { data } = await getSession();
      return { session: data.session === true, userId: data.userId };
    } catch {
      return { session: false };
    }
  };

  // On page load, fetch the user profile details and display them.
  useEffect(() => {
    let cancelled = false;

    (async () => {
      const { session, userId } = await checkSession();
      if (cancelled) return;

      // If there is no user signed in, redirect to the login page.
      if (!session) {
        router.replace("/account-management/login");
        return;
      }

      if (!userId) {
        setError("Please sign in");
        setCheckingSession(false);
        return;
      }
      
      // Otherwise, attempt to fetch the user profile details and display them on screen.
      try {
        const { data } = await getUser(userId);
        if (cancelled) return;

        console.log(data);

        setUsername(data.username);
        setBio(data.bio);
        const pictureNumber = (Number(userId) % 6) || 6;
        setProfilePicture(`/artsy${pictureNumber}.png`);
      } catch {
        if (cancelled) return;
        setError("We couldn't load your profile. Please refresh the page and try again.");
      } finally {
        if (!cancelled) setCheckingSession(false);
      }
    })();

    return () => {
      cancelled = true;
    };

  }, [router]);

  // Allows the user to log out of their account.
  const handleLogout = async(e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    setError("");
    setLoading(true);

    // Attempt to log the user out and redirect them to the home page.
    try {
      await postLogout();
      router.replace("/home");
    } catch {
      setError("We couldn't log you out. Please try again.");
    } finally {
      setLoading(false);
    }

  }

  if (checkingSession) return null;

  return (
  <div className="flex flex-row">
    <AccountNavBar />

    <div className="flex flex-col mr-[7%] min-w-0 flex-1 pb-50 items-end">
      <div className="ml-5 mb-5 w-full max-w-5xl overflow-hidden border border-gray-200 bg-white">
        <div className="flex flex-row items-center gap-5 bg-gray-200 px-10 py-8">
          <img
            className="h-30 w-30 rounded-full border-2 border-white object-cover shadow-sm"
            src={profilePicture}
            alt="Profile picture"
          />
          <h1 className="text-4xl font-semibold text-black">@{username}</h1>
        </div>

        <div className="min-h-48 px-10 py-8">
          <h2 className="text-2xl font-normal text-black underline">Bio</h2>
          <p className="mt-2 text-gray-600">{bio || "No bio yet."}</p>
        </div>
      </div>

      {error && (
        <div className="mx-4 my-4">
          <ErrorBanner message={error} />
        </div>
      )}

      <form onSubmit={handleLogout}>
        <div className="flex flex-row">
          <button
            type="submit"
            disabled={loading}
            className="bg-red-300 text-red-800 text-lg rounded-md py-2 px-6 mb-5 cursor-pointer disabled:opacity-50 transition-transform duration-150 hover:scale-[1.05] motion-reduce:transition-none motion-reduce:hover:scale-100"
          >
            {loading ? "Logging out..." : "Log Out"}
          </button>
        </div>
      </form>
    </div>
  </div>
);
}