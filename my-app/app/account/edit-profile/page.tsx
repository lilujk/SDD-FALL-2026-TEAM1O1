"use client"

import { useEffect, useState, type FormEvent} from "react";
import { useRouter } from "next/navigation";
import AccountNavBar from "@/components/AccountNavBar";
import { getSession, getUser, updateUserProfile } from "../../lib/api.js";
import ErrorBanner from "@/components/ErrorBanner";

// Form that allows users to edit their profile details.
export default function EditProfile() {
   const [username, setUsername] = useState("");
   const [email, setEmail] = useState("");
   const [bio, setBio] = useState("");
   const [loading, setLoading] = useState(false);
   const [checkingProfile, setCheckingProfile] = useState(true);
   const [error, setError] = useState("");
   const [userId, setUserId] = useState<string | null>(null);

   const router = useRouter();

   // On page load, display the edit form to the user and populate it with the user's current profile information.
   useEffect(() => {
      let cancelled = false;

      async function loadProfile() {
         try {
            const { data: session } = await getSession();

            // A user must be signed in to edit their profile; if they are not, redirect to login page.
            if (!session.session) {
            router.replace("/account-management/login");
            return;
            }

            if (!session.userId) {
            setError("Please sign in.");
            return;
            }

            // If the user is signed in, obtain their profile details and fill in the form with those fields.
            const { data: user } = await getUser(session.userId);
            if (cancelled) return;

            setUsername(user.username ?? "");
            setEmail(user.email ?? "");
            setBio(user.bio ?? "");
            setUserId(session.userId);
         } catch {
            if (!cancelled) {
               setError("We couldn't load your profile. Please refresh the page and try again.");
            }
         } finally {
            if (!cancelled) setCheckingProfile(false);
         }
      }

      loadProfile();

      return () => {
         cancelled = true;
      };
   }, [router]);

   // Function that runs when a user is done editing their profile.
   async function handleSave(event: FormEvent<HTMLFormElement>) {
      event.preventDefault();

      if (!userId) {
         setError("Please sign in.");
         return;
      }

      setError("");
      setLoading(true);

      try {
         // Save the user profile edits to the database.
         const { data: user } = await updateUserProfile(userId, {
            username,
            email,
            bio,
         });

         // After saving their changes, redirect the user to their new profile.
         router.replace("/account/profile");

      } catch {
         setError("We couldn't update your profile. Please try again.");
      } finally {
         setLoading(false);
      }
      }

   if (checkingProfile) return null;

   return (
      <div className="flex justify-center">
         {/* User profile editing form */}
        <form className="flex w-150 flex-col overflow-hidden rounded-xl border border-gray-300 text-black my-10 mx-8" onSubmit={handleSave}>
          <h1 className="border-b border-gray-300 px-2 py-1 text-xl">
            Edit Profile
          </h1>

          {error && (
            <div className="mx-4 my-4">
            <ErrorBanner message={error} />
            </div>
         )}
  
          <div>
            <div className="flex flex-col m-2 mb-5 px-2 mt-3">
              <p>Username</p>
              <input name="Username" type="text" className="border-1 border-black-300 rounded-md px-1 py-0.5" value={username} onChange={(event) => setUsername(event.target.value)}></input>
            </div>

            <div className="flex flex-col m-2 mb-5 px-2 mt-3">
              <p>Email</p>
              <input name="Email" type="email" className="border-1 border-black-300 rounded-md px-1 py-0.5" value={email} onChange={(event) => setEmail(event.target.value)}></input>
            </div>

            <div className="flex flex-col m-2 px-2">
            <p>Bio</p>
            <textarea
              name="Bio"
              className="border-1 border-black-300 rounded-md px-1 py-0.5 text-base leading-6 h-[100px]"
              maxLength={1000}
              value={bio}
              onChange={(event) => setBio(event.target.value)}
            />
            <p className="self-end text-sm text-gray-500" aria-live="polite">
              {1000 - bio.length} characters remaining
            </p>
          </div>

            <div className="flex flex-row">
               <button type="submit" disabled={loading} className="bg-black text-white text-md rounded-sm py-1 px-2 ml-3 mb-5 cursor-pointer"> 
               {loading ? "Saving..." : "Save Changes"}
               </button>
            </div>
          </div>
        </form>
      </div>
    );
  }
