"use client";

import { useState, useEffect } from "react";
import { type FormEvent } from "react";
import { getSession, getResource, patchResource } from "../../../../lib/api.js";

import ResourceTag, { type ResourceTagProps } from "@/components/ResourceTag";
import { useParams, useRouter } from "next/navigation";

import { getResourceDisplayTags } from "@/app/lib/resourceTags";

import ErrorBanner from "@/components/ErrorBanner";

type ResourceTagData = Pick<ResourceTagProps, "name" | "type">;

const priceOptions = ["Free", "Free with Registration", "Freemium", "Premium"];
const priceAccess: Record<string, number> = {
  Free: 0,
  "Free with Registration": 1,
  Freemium: 2,
  Premium: 3,
};

const mediumOptions = [
  "Video", "Book", "Web Tool", "Application", "Article", "Reference",
  "Blog", "Course", "Podcast", "Game", "Image", "Forum",
];
const mediumMappings: Record<string, number> = {
  Video: 0, Book: 1, "Web Tool": 2, Application: 3, Article: 4,
  Reference: 5, Blog: 6, Course: 7, Podcast: 8, Game: 9, Image: 10, Forum: 11,
};

const warningOptions = ["Epilepsy", "Nudity", "Blood/Gore", "Volume"];
const warningMappings: Record<string, number> = {
  Epilepsy: 0, Nudity: 1, "Blood/Gore": 2, Volume: 3,
};

// Form for updating details regarding a specific resource.
export default function EditResource() {
  // Variables to save the current details for the resource.
  const [description, setDescription] = useState("");
  const priceOptions = ["Free", "Freemium", "Premium"];
  const [title, setTitle] = useState("");
  const [link, setLink] = useState("");
  const [selectedPrice, setSelectedPrice] = useState("");
  const [selectedMedium, setSelectedMedium] = useState("");
  const [warningTags, setWarningTags] = useState<string[]>([]);
  const [topicalInput, setTopicalInput] = useState("");
  const [topicalTags, setTopicalTags] = useState<string[]>([]);
  const [certified, setCertified] = useState(false);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [checkingSession, setCheckingSession] = useState(true);

  const { resourceId } = useParams<{ resourceId: string }>();
  const router = useRouter();

  // On page load, fetch all of the current resource information, and display it in an editable format.
  useEffect(() => {
    let cancelled = false;

    (async () => {
      try {
        // Must verify that the user is signed in and is the same user who shared this resource.
        const { data: session } = await getSession();

        if (!session.session) {
          router.replace("/account-management/login");
          return;
        }

        const { data: resource } = await getResource(resourceId);

        // If the user is not signed in or the owner of the resource, divert them to the search page.
        if (String(resource.userId) !== String(session.userId)) {
          router.replace("/explore");
          return;
        }

        if (cancelled) return;

        // Capture the users edits for each/all of the fields.
        setTitle(resource.title ?? "");
        setLink(resource.link ?? "");
        setDescription(resource.description ?? "");
        const displayTags = await getResourceDisplayTags(resource);
        if (cancelled) return;

        setSelectedPrice(displayTags.find((tag) => tag.type === "price")?.name ?? "");
        setSelectedMedium(displayTags.find((tag) => tag.type === "medium")?.name ?? "");
        setWarningTags(
          displayTags.filter((tag) => tag.type === "warning").map((tag) => tag.name)
        );
        setTopicalTags(
          displayTags.filter((tag) => tag.type === "topical").map((tag) => tag.name)
        );
      } catch {
        if (!cancelled) {
          setError("We couldn't load this resource for editing. Please try again.");
        }
      } finally {
        if (!cancelled) setCheckingSession(false);
      }
    })();

    return () => {
      cancelled = true;
    };
  }, [resourceId, router]);

  function toggleWarningTag(warning: string) {
  setWarningTags((current) =>
    current.includes(warning)
      ? current.filter((tag) => tag !== warning)
      : [...current, warning]
  );
}

function addTopicalTag() {
  const tag = topicalInput.trim().toLowerCase().replace(/\b\w/g, (letter) =>
    letter.toUpperCase()
  );

  if (!tag || topicalTags.includes(tag)) return;

  setTopicalTags((current) => [...current, tag]);
  setTopicalInput("");
}

  // On submit, save the user's edits to the resource.
  const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError("");
    setLoading(true);

    try {
      const { data: session } = await getSession();

      // Verify that the user is still signed in; otherwise, send them back to log in.
      if (!session.session) {
        router.replace("/account-management/login");
        return;
      }

      // Save the resource changes in the database.
      await patchResource(resourceId, {
        title,
        link,
        description,
        free: priceAccess[selectedPrice],
        medium: mediumMappings[selectedMedium],
        warnings: warningTags.map((warning) => warningMappings[warning]),
        tags: topicalTags,
      });

      // Display the updated resource page with the users changes.
      router.push(`/individual-resource/${resourceId}`);
    } catch {
      setError("We couldn't save your changes. Please check your details and try again.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="flex justify-center">
      {/* Display the resource editing form with inputs for the user to make changes*/}
      <div className="flex w-150 flex-col overflow-hidden rounded-xl border border-gray-300 text-black my-10 mx-8">
        <h1 className="border-b border-gray-300 px-2 py-1 text-xl">
          Edit Resource
        </h1>

        <form onSubmit={handleSubmit}>
          {error && (
          <div className="ml-5 mb-3">
              <ErrorBanner message={error} />
          </div>
          )}

          <div className="flex flex-col m-2 mb-5 px-2 mt-3">
            <p>Resource Title</p>
            <input
              name="Resource Title"
              value={title}
              onChange={(event) => setTitle(event.target.value)}
              className="border-1 border-black-300 rounded-md px-1 py-0.5"
            />
          </div>
          
          <div className="flex flex-col m-2 mb-5 px-2">
            <p>Resource Link</p>
            <input
              name="Resource Link"
              value={link}
              onChange={(event) => setLink(event.target.value)}
              className="border-1 border-black-300 rounded-md px-1 py-0.5"
            />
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
            <div className="flex flex-wrap gap-2">
              {warningOptions.map((warning) => (
                <ResourceTag
                  key={warning}
                  name={warning}
                  type="warning"
                  selected={warningTags.includes(warning)}
                  onClick={() => toggleWarningTag(warning)}
                />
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
                className="cursor-pointer rounded-md border bg-black px-2 text-white"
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
                      setTopicalTags((current) =>
                        current.filter((_, tagIndex) => tagIndex !== index)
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

          <div className="flex flex-row">
            <button type="submit" disabled={loading} className="bg-black text-white text-sm rounded-sm py-1 px-2 ml-3 mb-5 cursor-pointer"> 
            {loading ? "Saving..." : "Save Changes"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}