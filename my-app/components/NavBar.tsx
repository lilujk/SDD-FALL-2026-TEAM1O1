"use client";

import Link from "next/link";

// The component is storing the NavBar used across all pages of our site.
export default function NavBar() {
  return (
    <nav className="flex justify-between items-center p-4 text-black">
      <Link href="/home" className="text-2xl font-bold hover:text-gray-300">
        ART 1O1
      </Link>

      <div className="flex items-center gap-6 text-xl">
        <Link className="hover:text-gray-300" href="/explore">Find Resource</Link>
        <Link className="hover:text-gray-300" href="/add-resource">Add Resource</Link>
        <Link className="hover:text-gray-300" href="/about">About</Link>
        <Link className="hover:text-gray-300" href="/account-management/login">Account</Link>
      </div>
    </nav>
  );
}