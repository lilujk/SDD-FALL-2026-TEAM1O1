"use client";

import { useState, useEffect } from "react";
import { useParams } from "next/navigation";

import { getResource, getResourceSearch, getTag } from "../../lib/api.js";
import { ResourceTagProps } from "@/components/ResourceTag";
import ResourceListing from "@/components/ResourceListing";
import { getResourceDisplayTags } from "@/app/lib/resourceTags";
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
  warnings?: ResourceTagProps[] | null;
  price?: string | null;
  displayTags?: ResourceTagProps[];
};

const toTitleCase = (text: string) => text.trim().toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase());

// This page fetches all of the resources that belong to a specific tag, and displays them
export default function IndividualTag() {
    const { tagId } = useParams<{ tagId: string }>();
    const [tagName, setTagName] = useState("");
    const [resources, setResources] = useState<Resource[]>([]);
    const [error, setError] = useState("");
    const [loading, setLoading] = useState(false);

    /* 
     * On page load, get the tag name from its tag id, and use the
     * tag name to fetch all of the resources that belong to that tag
     */

    useEffect(() => {
        let cancelled = false;

        const load = async () => {
            setError("");
            setLoading(true);
            try {
                const { data: tagData } = await getTag(tagId);
                console.log("tagData:", tagData);
                console.log("typeof name:", typeof tagData?.name, tagData?.name);
                                
                if (cancelled) return;
                setTagName(tagData.name);

                const { data: resourceIds } = await getResourceSearch({
                    title: "",
                    author: "",
                    tags: tagData.name,
                });

                const fetchedResources = await Promise.all(
                    resourceIds.map(async (id: number | string) => {
                        const { data } = await getResource(id);

                        return {
                        ...data,
                        id: data.id ?? id,
                        displayTags: await getResourceDisplayTags(data),
                        };
                    })
                );

                if (!cancelled) setResources(fetchedResources);
            } catch {
                if (!cancelled) {
                    setError("We couldn't load this topic's resources. Please try again.");
                }
            } finally {
                if (!cancelled) setLoading(false);
            }
        };

        load();
        return () => { cancelled = true; };
    }, [tagId]);

    return (
        <div className="mx-auto flex w-full max-w-3xl flex-col items-center text-black px-4 py-8">
            <div className="mb-6 text-center">
                <p className="text-5xl">{toTitleCase(tagName)}</p>
                <p className="mt-2 text-2xl">Posted Resources</p>
            </div>

            <div className="mb-10 flex w-full min-w-0 flex-col gap-2 pb-32">
                {error && (
                    <div className="mx-4 my-4">
                        <ErrorBanner message={error} />
                    </div>
                )}

                {!loading && !error && resources.length === 0 && (
                    <p className="text-center text-black">No resources found.</p>
                )}

                {resources.map((resource) => {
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
    );
}