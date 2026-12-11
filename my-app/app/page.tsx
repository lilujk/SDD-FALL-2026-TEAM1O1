import { redirect } from "next/navigation";

// The landing page of the website - redirects to the home page.
export default function Root() {
  redirect("/home");
}