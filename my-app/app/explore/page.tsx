"use client";
import { FormEvent, useEffect, useMemo, useState } from "react";
import SearchPane from "@/components/SearchPane";
import ResourceListing from "@/components/ResourceListing";
import ResourceTag, { type ResourceTagProps } from "@/components/ResourceTag";
import Link from 'next/link';

import {getResourceSearch, getResource, getSearchResources}  from "../lib/api.js";
import { getResourceDisplayTags } from "@/app/lib/resourceTags";
import FormCheckboxInput from "@/components/FormCheckbox.js";
import { PassThrough } from "stream";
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


type Id = number | string;

const mediumNameById: Record<number, string> = {
  0: "Video",
  1: "Book",
  2: "Web Tool",
  3: "Application",
  4: "Article",
  5: "Reference",
  6: "Blog",
  7: "Course",
  8: "Podcast",
  9: "Game",
  10: "Image",
  11: "Forum",
};

function isNotFound(err: any) {
  return err?.response?.status === 404 || err?.status === 404;
}

/* This page sets up the heart of the site; this is where users will be able to search for resources
   that fit what they are looking to learn more about. Users will be able to do a simple search or
   an advanced search which allows the user to search by title, author, tags, warnings, and more.
 *  */
export default function Explore({}) {
  const [tagNamesQ, setTagNamesQ] = useState("");
  const [authorQ, setAuthorQ] = useState("");
  const [titleQ, setTitleQ] = useState("");
  const [generalSearchQ, setGeneralSearchQ] = useState("");
  const [resourceIds, setResourceIds] = useState([]);
  const [resources, setResources] = useState<Resource[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [searched, setSearched] = useState(false);

  // Load the default resource list when Explore first opens.
  useEffect(() => {
    let cancelled = false;

    async function loadDefaultResources() {
      setLoading(true);
      setError("");

      try {
        const { data: ids } = await getSearchResources();
        const fetchedResources: Resource[] = await Promise.all(
          (ids as Id[]).map(async (id) => {
            const { data } = await getResource(id);

            return {
              ...data,
              id: data.id ?? id,
              displayTags: await getResourceDisplayTags(data),
            };
          })
        );

        if (!cancelled) setResources(fetchedResources);
      } catch (err) {
        console.error(err);
        if (!cancelled) {
          setError("We couldn't load resources right now. Please refresh the page and try again.");
        }
      } finally {
        if (!cancelled) {
          setSearched(true);
          setLoading(false);
        }
      }
    }

    void loadDefaultResources();

    return () => {
      cancelled = true;
    };
  }, []);


  // This function sets up how each type of search is carried out (which functions are used)
  async function handleSearch(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    // const tagsQ = tagNames.trim();
    // const authorQ = author.trim();
    // const titleQ = title.trim();
    // const generalQ = generalSearch.trim();

    setTagNamesQ(tagNamesQ.trim());
    setAuthorQ(authorQ.trim());
    setTitleQ(titleQ.trim());
    setGeneralSearchQ(generalSearchQ.trim());

    if (!tagNamesQ && !authorQ && !titleQ && !generalSearchQ) return;

    setLoading(true);
    setError("");

    try {

      let ids: Id[] = [];
      let gids: Id[] = [];

      if (tagNamesQ || authorQ || titleQ) {
        const { data } = await getResourceSearch({
          title: titleQ,
          author: authorQ,
          tags: tagNamesQ,
        });

        ids = data;
      }

      if (generalSearchQ) {
        const [byTitle, byAuthor, byTags] = await Promise.all([
          getResourceSearch({ title: generalSearchQ, author: "", tags: "" }),
          getResourceSearch({ title: "", author: generalSearchQ, tags: "" }),
          getResourceSearch({ title: "", author: "", tags: generalSearchQ }),
        ]);

        gids = [...byTitle.data, ...byAuthor.data, ...byTags.data];
      }


      const uniqueIds = Array.from(new Set([...ids, ...gids]));
      const fetchedResources: Resource[] = await Promise.all(
        uniqueIds.map(async (id) => {
          const { data } = await getResource(id);

          return {
            ...data,
            id: data.id ?? id,
            displayTags: await getResourceDisplayTags(data),
          };
        })
      );

      setResources(fetchedResources);
    } catch (err) {
      console.error(err);
      setError("Something went wrong while searching. Please try again.");
      setResourceIds([]);
    } finally {
      setSearched(true);
      setLoading(false);
    }
  }

  return (
    <div className="flex flex-col items-end">
      {/* Simple search bar */}
      <div className="flex flex-col m-2 mt-5">
      <form onSubmit={handleSearch} className="relative">
        <input
          name="Search"
          type="search"
          placeholder="Explore Resources"
          value={generalSearchQ}
          onChange={(e) => setGeneralSearchQ(e.target.value)}
          className="border border-black text-black placeholder:text-black rounded-sm px-2 py-0.5 pr-9 min-w-175"
        />
        <button
          type="submit"
          aria-label="Search"
          className="absolute right-2 top-1/2 -translate-y-1/2 cursor-pointer"
        >
          <img
            src="/search.png"
            alt=""
            aria-hidden="true"
            className="h-5 w-5 object-contain"
          />
        </button>
      </form>
    </div>

      {/* Advanced search bar */}
      <div className="flex w-full flex-row items-start gap-5">
        <div className="ml-5 mt-2 shrink-0">
          <form
            onSubmit={handleSearch}
            className="flex min-w-75 flex-col overflow-hidden rounded-xl border border-gray-300 text-black mb-10"
          >
            {/* <h1 className="border-b border-gray-300 px-2 py-1 text-xl">
              Advanced Search
            </h1> */}

            <div>
              <div className="flex flex-col m-2">
                <p>Resource Title</p>
                <input
                  name="Resource Title"
                  value = {titleQ}
                  onChange={(e) => setTitleQ(e.target.value)}
                  className="border-1 border-black-300 rounded-md px-1 py-0.5"
                />
              </div>

              <div className="flex flex-col m-2">
                <p>Resource Author</p>
                <input
                  name="Resource Author"
                  value = {authorQ}
                  onChange={(e) => setAuthorQ(e.target.value)}
                  className="border-1 border-black-300 rounded-md px-1 py-0.5"
                />
              </div>

              <div className="flex flex-col m-2">
                <p>Include Tag(s)</p>
                <input
                  name="Include Tag(s)"
                  value={tagNamesQ}
                  onChange={(e) => setTagNamesQ(e.target.value)}
                  className="border-1 border-black-300 rounded-md px-1 py-0.5"
                />
              </div>
              <p className="text-sm text-slate-500 pb-2 pl-2">* Must be a comma separated list, no spaces</p>

              <div className="flex flex-row">
                <button
                  type="submit"
                  disabled={loading}
                  className="bg-black text-white text-sm rounded-sm py-1 px-2 ml-3 mt-3 mb-5 cursor-pointer disabled:opacity-50"
                >
                  {loading ? "Searching..." : "Search"}
                </button>
              </div>
            </div>
          </form>
        </div>

        <div className="mb-10 flex min-w-0 flex-1 flex-col gap-2">
          {error && (
            <div className="mx-4 my-4">
              <ErrorBanner message={error} />
            </div>
          )}

          {searched && !loading && !error && resources.length === 0 && (
            <p className="text-black">No resources found.</p>
          )}

          {/* Displays the search results that were matched using resource listing cards */}
          {resources.map((resource) => {
            const mediumName = resource.medium == null ? "" : mediumNameById[resource.medium] ?? "";
            const tags = resource.displayTags ?? [];

            return (
              <div key={resource.id} className="flex items-center gap-3">
                <div className="min-w-0 flex-1">
                  <ResourceListing
                    title={resource.title}
                    description={resource.description}
                    tags={tags}
                    link={`/individual-resource/${resource.id}`}
                  />
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
}


/* Fabricated list of resources for display / tempo demo purposes */

// const title = "Poline — Esoteric Color Palette Generation Library";
// const description =
//   "Poline is an interactive color palette generator that helps you explore and create distinctive color combinations. Adjust colors and their positions to shape a palette that fits your project.";
// const tags = [
//   { name: "Color", type: "topical" },
//   { name: "Palettes", type: "topical" },
//   { name: "Hues", type: "topical" },
//   { name: "Web Tool", type: "medium" },
//   { name: "Free", type: "price" },
// ] as const;

// const title2 = "Google Fonts";
// const description2 =
//   "Google Fonts is a library where you can browse, preview, and download open-source fonts for your projects. It makes it easy to explore different type styles and find one that fits your design.";
// const tags2 = [
//   { name: "Fonts", type: "topical" },
//   { name: "Typography", type: "topical" },
//   { name: "Web Tool", type: "medium" },
//   { name: "Free", type: "price" },
// ] as const;

// const title3 = "Line of Action";
// const description3 =
//   "Line of Action provides timed photo references to help artists practice figure drawing, gesture, proportions, and movement.";
// const tags3 = [
//   { name: "Figure Drawing", type: "topical" },
//   { name: "Anatomy", type: "topical" },
//   { name: "Sketching", type: "topical" },
//   { name: "Web Tool", type: "medium" },
//   { name: "Free", type: "price" },
//   { name: "Nudity", type: "warning" },
// ] as const;

// const title4 = "Krita";
// const description4 =
//   "Krita is a free, open-source digital painting program for creating illustrations, concept art, comics, and animations.";
// const tags4 = [
//   { name: "Digital Art", type: "topical" },
//   { name: "Sketching", type: "topical" },
//   { name: "Drawing", type: "topical" },
//   { name: "Application", type: "medium" },
//   { name: "Free", type: "price" },
// ] as const;
