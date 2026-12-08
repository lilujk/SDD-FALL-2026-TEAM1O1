"use client";

import { useEffect, useState, type FormEvent } from "react";

import ResourceTag, { type ResourceTagProps } from "@/components/ResourceTag";

import { useRouter } from "next/navigation";
import { getSession, postResource } from "../lib/api.js";

// This page essentially serves as a form for users to share new resources to the site
export default function AddResource() {
  const router = useRouter();

  // Initializing variables to capture the user inputs and other needed status states
  const [title, setTitle] = useState("");
  const [link, setLink] = useState("");
  const [description, setDescription] = useState("");
  const [mediumInput, setMediumInput] = useState("");
  const [warningInput, setWarningInput] = useState("");
  const [topicalInput, setTopicalInput] = useState("");
  const [certified, setCertified] = useState(false);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [selectedPrice, setSelectedPrice] = useState("");
  const [selectedMedium, setSelectedMedium] = useState("");
  const [checkingSession, setCheckingSession] = useState(true);

  const priceOptions = ["Free", "Free with Registration", "Freemium", "Premium"];
  const priceAccess: Record<string, number> = {
    "Free": 0,
    "Free with Registration": 1,
    "Freemium": 2,
    "Premium": 3,
  };

  const mediumOptions = [ "Video", "Book", "Web Tool", "Application", "Article", "Reference", "Blog", "Course", "Podcast", "Game", "Image", "Forum", ]
  const mediumMappings: Record<string, number> = {
      "Video": 0,
      "Book": 1,
      "Web Tool": 2,
      "Application": 3,
      "Article": 4,
      "Reference": 5,
      "Blog": 6,
      "Course": 7,
      "Podcast": 8,
      "Game": 9,
      "Image": 10,
      "Forum": 11,
  };

  const [warningTags, setWarningTags] = useState<string[]>([]);

  const addWarningTag = () => {
    const tag = toTitleCase(warningInput);
    if (!tag) return;

    setWarningTags((currentTags) =>
      currentTags.includes(tag) ? currentTags : [...currentTags, tag]
    );
    setWarningInput("");
  };
  
  const [topicalTags, setTopicalTags] = useState<string[]>([]);

  const addTopicalTag = () => {
    const tag = toTitleCase(topicalInput);
    if (!tag) return;

    setTopicalTags((currentTags) =>
      currentTags.includes(tag) ? currentTags : [...currentTags, tag]
    );
    setTopicalInput("");
  };

  // This function is used to check/verify that a user is signed in
  // Add resource functionality should only be allowed if the user has an account and is signed in
  const checkSession = async (): Promise<{ session: boolean; userId?: string }> => {
    try {
      const { data } = await getSession();
      return { session: data.session === true, userId: data.userId };
    } catch {
      return { session: false };
    }
  };

  const toTitleCase = (text: string) => text.trim().toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase());
  
  useEffect(() => {
    let cancelled = false;
  
    (async () => {
      const { session, userId } = await checkSession();
      if (cancelled) return;
  
      // Upon page load, if the user is not signed into an account, redirect them to the login page
      if (!session) {
        router.replace("/account-management/login");
        return;
      }
  
      if (!userId) {
        setError("Could not determine your user ID");
      }
  
      setCheckingSession(false);
    })();
  
    return () => {
      cancelled = true;
    };
  }, [router]);
  
  if (checkingSession) return null;  

  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
  event.preventDefault();
  setError("");

  // AI Certification checkbox must be verified before the form is able to be submitted
  // Otherwise, set error messsage for error banner
  if (!certified) {
    setError("Please check the certification box.");
    return;
  }

  if (!selectedPrice) {
    setError("Please select a pricing option.");
    return;
  }

  setLoading(true);
  try {
    const { data: session } = await getSession();

    // Double checking that the user is logged in; otherwise, redirect to login page
    if (!session.session || !session.userId) {
      router.push("/account/login");
      return;
    }

    // Send the user's new resource details to the database
    await postResource(session.userId, {
      title,
      userId: session.userId,
      link: link,
      description,
      access: priceAccess[selectedPrice],
      medium: mediumMappings[selectedMedium],
      tags: topicalTags,
      approved: true,
    });

    // After creating the new resource, redirect the user to the search page
    router.push("/explore");
  } catch (err) {
    setError(err instanceof Error ? err.message : "Could not submit resource.");
  } finally {
    setLoading(false);
  }
};

  return (
    <div className="flex justify-center">
      {/* Add Resource Form */}
      <div className="flex w-150 flex-col overflow-hidden rounded-xl border border-gray-300 text-black my-10 mx-8">
        <h1 className="border-b border-gray-300 px-2 py-1 text-xl">
          Add Resource
        </h1>

        <form onSubmit={handleSubmit}>
          <div className="flex flex-col m-2 mb-5 px-2 mt-3">
            <p>Resource Title</p>
            <input 
            name="Resource Title" 
            className="border-1 border-black-300 rounded-md px-1 py-0.5"
            onChange={(event) => setTitle(event.target.value)}>
            </input>
          </div>
          
          <div className="flex flex-col m-2 mb-5 px-2">
            <p>Resource Link</p>
            <input 
            name="Resource Link" 
            className="border-1 border-black-300 rounded-md px-1 py-0.5"
            onChange={(event) => setLink(event.target.value)}>
            </input>
          </div>

          <div className="flex flex-col m-2 px-2">
            <p>Resource Description</p>
            <textarea
              name="Resource Description"
              className="border-1 border-black-300 rounded-md px-1 py-0.5 text-base leading-6 h-[100px]"
              maxLength={1000}
              value={description}
              onChange={(event) => setDescription(event.target.value)}
            />
            <p className="self-end text-sm text-gray-500" aria-live="polite">
              {1000 - description.length} characters remaining
            </p>
          </div>

          {/* The following are selections for the user to specify any related tags for the resource */}

          <div className="m-2 mt-0 mb-5 px-2">
            <p>Select Pricing Tag</p>
            <div className="flex gap-2">
              {priceOptions.map((price) => (
                <ResourceTag
                  key={price}
                  name={price}
                  type="price"
                  selected={selectedPrice === price}
                  onClick={() => setSelectedPrice(price)}
                />
              ))}
            </div>
          </div>

          <div className="flex flex-col m-2 mb-5 px-2">
            <p>Select Medium Tag</p>
            <div className="flex flex-wrap gap-2">
              {mediumOptions.map((medium) => (
                <ResourceTag
                  key={medium}
                  name={medium}
                  type="medium"
                  selected={selectedMedium === medium}
                  onClick={() => setSelectedMedium(medium)}
                />
              ))}
            </div>
          </div>

          <div className="flex flex-col m-2 mb-5 px-2">
            <p>Select Warning Tags</p>

            <div className="flex gap-2">
              <input
                name="Select Warning Tags"
                value={warningInput}
                onChange={(event) => setWarningInput(event.target.value)}
                onKeyDown={(event) => {
                  if (event.key === "Enter") {
                    event.preventDefault();
                    addWarningTag();
                  }
                }}
                className="min-w-0 flex-1 rounded-md border border-black-300 px-1 py-0.5"
                placeholder="Type to create a warning tag"
              />
              <button
                type="button"
                onClick={addWarningTag}
                className="rounded-md border text-bold bg-black text-white px-2 cursor-pointer"
                aria-label="Add warning tag"
              >
                +
              </button>
            </div>

            <div className="mt-2 flex flex-wrap gap-2">
              {warningTags.map((tag, index) => (
                <span
                  key={`${tag}-${index}`}
                  className="flex items-center gap-2 rounded-md bg-red-100 px-2 py-1"
                >
                  {tag}
                  <button
                    type="button"
                    onClick={() =>
                      setWarningTags((currentTags) =>
                        currentTags.filter((_, tagIndex) => tagIndex !== index)
                      )
                    }
                    className="cursor-pointer"
                    aria-label={`Remove ${tag}`}
                  >
                    ×
                  </button>
                </span>
              ))}
            </div>
          </div>

          <div className="flex flex-col m-2 mb-5 px-2">
            <p>Select Topical Tags</p>

            <div className="flex gap-2">
              <input
                name="Select Topical Tags"
                value={topicalInput}
                onChange={(event) => setTopicalInput(event.target.value)}
                onKeyDown={(event) => {
                  if (event.key === "Enter") {
                    event.preventDefault();
                    addTopicalTag();
                  }
                }}
                className="min-w-0 flex-1 rounded-md border border-black-300 px-1 py-0.5"
                placeholder="Type to create a topical tag"
              />
              <button
                type="button"
                onClick={addTopicalTag}
                className="rounded-md border bg-black px-2 text-white cursor-pointer"
                aria-label="Add topical tag"
              >
                +
              </button>
            </div>

            <div className="mt-2 flex flex-wrap gap-2">
              {topicalTags.map((tag, index) => (
                <span
                  key={`${tag}-${index}`}
                  className="flex items-center gap-2 rounded-md bg-gray-200 px-2 py-1"
                >
                  {tag}
                  <button
                    type="button"
                    onClick={() =>
                      setTopicalTags((currentTags) =>
                        currentTags.filter((_, tagIndex) => tagIndex !== index)
                      )
                    }
                    className="cursor-pointer"
                    aria-label={`Remove ${tag}`}
                  >
                    ×
                  </button>
                </span>
              ))}
            </div>
          </div>

          {/* AI Certification checkbox; user must agree to this statement to share their resource */}

          <div className="flex flex-row m-2 mb-5 px-2 gap-2">
            <input name="I certify statement" type="checkbox" onChange={(event) => setCertified(event.target.checked)}></input>
            <p className="text-sm">I assert that, to my knowledge, the content I am sharing is not AI-generated or stolen. </p>
          </div>

          <div className="flex flex-row">
            <button className="bg-black text-white text-sm rounded-sm py-1 px-2 ml-3 mb-5 cursor-pointer">Submit</button>
          </div>
        </form>
      </div>
    </div>
  );
}