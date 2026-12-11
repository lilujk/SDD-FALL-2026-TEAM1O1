import React from "react";

// Represents a listing for a news article on the news page.
export default function NewsArticle({
  title = "News Title",
  description = "News Desc",
  url = "News Link",
  source = "Example News",
}) {
  return (
    <article className="w-full max-w-3xl rounded-lg border border-slate-200 bg-white p-6 text-left shadow-sm">
      <h2 className="text-xl font-semibold leading-snug text-slate-900 sm:text-2xl">
        {title}
      </h2>

      <p className="mt-3 text-base leading-relaxed text-slate-600">
        {description}
      </p>

      <a
        href={url}
        target="_blank"
        rel="noopener noreferrer"
        className="mt-5 inline-flex items-center gap-2 rounded-md bg-pink-400 px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-pink-200 focus:outline-none focus-visible:ring-2 focus-visible:ring-slate-900 focus-visible:ring-offset-2"
      >
        Read on {source}
        <svg
          xmlns="http://www.w3.org/2000/svg"
          viewBox="0 0 20 20"
          fill="currentColor"
          className="h-4 w-4"
          aria-hidden="true"
        >
          <path d="M11 3a1 1 0 100 2h2.586l-6.293 6.293a1 1 0 101.414 1.414L15 6.414V9a1 1 0 102 0V4a1 1 0 00-1-1h-5z" />
          <path d="M5 5a2 2 0 00-2 2v8a2 2 0 002 2h8a2 2 0 002-2v-3a1 1 0 10-2 0v3H5V7h3a1 1 0 000-2H5z" />
        </svg>
        <span className="sr-only">(opens in a new tab)</span>
      </a>
    </article>
  );
}