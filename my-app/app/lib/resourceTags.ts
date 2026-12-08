import { getTag } from "./api.js";
import type { ResourceTagProps } from "@/components/ResourceTag";

type ResourceData = {
  tags?: Array<number | string> | null;
  medium?: number | null;
  access?: number | null;
  free?: number | null;
  price?: string | null;
  warnings?: Array<number | string> | null;
};

const toTitleCase = (text: string) =>
  text.trim().toLowerCase().replace(/\b\w/g, (letter) => letter.toUpperCase());

// medium mappings for hardcoded medium values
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

// price mappings for hardcoded price values
const priceByAccess: Record<number, string> = {
  0: "Free",
  1: "Free with Registration",
  2: "Freemium",
  3: "Premium",
};

const warningNameById: Record<number, string> = {
  0: "Epilepsy",
  1: "Nudity",
  2: "Blood/Gore",
  3: "Volume",
};

// this is a helper method used to aid in displaying the fetched tags for resource listings across the site
export async function getResourceDisplayTags(
  resource: ResourceData
): Promise<ResourceTagProps[]> {
  const topicalTags = await Promise.all(
    (resource.tags ?? []).map(async (tagId) => {
      const { data: tag } = await getTag(tagId);
      return {
        name: toTitleCase(tag.name),
        type: "topical" as const,
        isReal: true,
        id: String(tag.id),
      };
    })
  );

  const mediumName =
    resource.medium == null
      ? ""
      : mediumNameById[Number(resource.medium)] ?? "";

  const access = resource.access ?? resource.free;
  const priceName =
    resource.price ??
    (access == null ? "" : priceByAccess[Number(access)] ?? "");

  const warningTags = (resource.warnings ?? []).map((warningId) => ({
    name: warningNameById[Number(warningId)] ?? String(warningId),
    type: "warning" as const,
  }));

  return [
    ...topicalTags,
    ...(mediumName ? [{ name: mediumName, type: "medium" as const }] : []),
    ...(priceName ? [{ name: priceName, type: "price" as const }] : []),
    ...warningTags,
  ];
}