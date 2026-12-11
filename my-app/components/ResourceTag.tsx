"use client";

import Link from "next/link";

export type ResourceTagType = "medium" | "price" | "topical" | "warning";

// Used for setting the categories of different tags and assigning them a display color.
const backgroundColors: Record<ResourceTagType, string> = {
  medium: "bg-blue-100",
  price: "bg-emerald-100",
  topical: "bg-gray-200",
  warning: "bg-red-100",
}

export type ResourceTagProps = {
  name: string;
  type: ResourceTagType;
  selected?: boolean;
  onClick?: () => void;
  isReal?: boolean;
  id?: string;
};

// Establishes the consistent styling for tags across all pages of the site.
export default function ResourceTag({
  name,
  type,
  selected = false,
  onClick,
  isReal = false,
  id = "",
}: ResourceTagProps) {
  const backgroundColor =
  type === "price" && onClick
    ? selected
      ? "bg-emerald-100"
      : "bg-gray-100"
    : type === "medium" && onClick
      ? selected
        ? "bg-blue-100"
        : "bg-gray-100"
    : type === "warning" && onClick
      ? selected
        ? "bg-red-100"
        : "bg-gray-100"
      : backgroundColors[type];

  const isInteractive = Boolean(onClick || (isReal && id !== ""));

  const className = `inline-flex items-center justify-center rounded-[0.5vw] px-2 py-1 text-center text-black no-underline ${backgroundColor} ${
    isInteractive ? "cursor-pointer" : "cursor-default"
  }`;

  if (onClick) {
    return (
      <button
        type="button"
        aria-pressed={selected}
        onClick={onClick}
        className={className}
      >
        {name}
      </button>
    );
  }

  if (isReal && id != "") {
    return (
      <Link
        href={`/individual-tag/${id}`}
        className={`${className} hover:brightness-95`}
      >
        {name}
      </Link>
    )
  }

  return <div className={className}>{name}</div>;
}