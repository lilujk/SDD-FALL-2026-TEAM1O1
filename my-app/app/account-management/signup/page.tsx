"use client";

import { useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import { postUser } from "../../lib/api.js";

export default function Signup() {
  const router = useRouter();
  const [username, setUsername] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");

    if (password !== confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    setLoading(true);
    try {
      await postUser({ username, email, password });
      router.replace("/account-management/login");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not create account.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex justify-center">
      <div className="my-10 mx-8 flex w-150 flex-col overflow-hidden rounded-xl border border-gray-300 text-black">
        <h1 className="border-b border-gray-300 px-2 py-1 text-xl">
          Account Sign Up
        </h1>

        <form onSubmit={handleSubmit}>
          <div className="m-2 mt-3 mb-5 flex flex-col px-2">
            <label htmlFor="username">Username</label>
            <input
              id="username"
              type="text"
              required
              value={username}
              onChange={(event) => setUsername(event.target.value)}
              className="rounded-md border border-gray-400 px-1 py-0.5"
            />
          </div>

          <div className="m-2 mt-3 mb-5 flex flex-col px-2">
            <label htmlFor="email">Email</label>
            <input
              id="email"
              type="email"
              required
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              className="rounded-md border border-gray-400 px-1 py-0.5"
            />
          </div>

          <div className="m-2 mb-5 flex flex-col px-2">
            <label htmlFor="password">Password</label>
            <input
              id="password"
              type="password"
              required
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              className="rounded-md border border-gray-400 px-1 py-0.5"
            />
          </div>

          <div className="m-2 mb-5 flex flex-col px-2">
            <label htmlFor="confirmPassword">Confirm Password</label>
            <input
              id="confirmPassword"
              type="password"
              required
              value={confirmPassword}
              onChange={(event) => setConfirmPassword(event.target.value)}
              className="rounded-md border border-gray-400 px-1 py-0.5"
            />
          </div>

          {error && <p className="mx-4 mb-3 text-red-600">{error}</p>}

          <div className="flex items-center justify-between">
            <p className="m-2 mb-5 px-2 text-sm">
              Have an account already?{" "}
              <Link href="/account-management/login" className="text-blue-600 underline">
                Log in
              </Link>
            </p>

            <button
              type="submit"
              disabled={loading}
              className="mr-4 mb-5 ml-3 cursor-pointer rounded-sm bg-black px-2 py-1 text-white disabled:opacity-50"
            >
              {loading ? "Signing Up..." : "Sign Up"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}