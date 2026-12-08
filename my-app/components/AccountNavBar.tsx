"use client";

import Link from "next/link";

/* This component is used for the Account pages
 * It includes all Account functions and options for a signed in user
 */
export default function AccountNavBar() {
  return (
    <nav className="flex flex-col items-center gap-6 text-xl text-black mx-5 mb-10">
        <Link className="p-2 w-full border-1 border-solid border-black rounded-lg transition-transform duration-150 hover:scale-[1.03] motion-reduce:transition-none motion-reduce:hover:scale-100" href="/account/edit-profile">Edit Profile</Link>
        <Link className="p-2 w-full border-1 border-solid border-black rounded-lg transition-transform duration-150 hover:scale-[1.03] motion-reduce:transition-none motion-reduce:hover:scale-100" href="/account/your-resources">Your Resources</Link>
        <Link className="p-2 w-full border-1 border-solid border-black rounded-lg transition-transform duration-150 hover:scale-[1.03] motion-reduce:transition-none motion-reduce:hover:scale-100" href="/account/saved-resources">Saved Resources</Link>
        <Link className="p-2 w-full border-1 border-solid border-black rounded-lg transition-transform duration-150 hover:scale-[1.03] motion-reduce:transition-none motion-reduce:hover:scale-100" href="/account/saved-tags">Saved Tags</Link>
        <Link className="p-2 w-full border-2 border-green-600 bg-green-100 rounded-lg text-green-600 transition-transform duration-150 hover:scale-[1.03] motion-reduce:transition-none motion-reduce:hover:scale-100" href="/add-resource">Add Resource</Link>    </nav>
  );
}