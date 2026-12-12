"use client";

import { useState } from "react";

import { useRouter } from "next/navigation";
import { getSession, toggleCommentLike } from "@/app/lib/api.js";

type CommentProps = {
  resourceId: string;
  commentId: number;
  author: string;
  comment: string;
  likecount: number;
  isLiked: boolean;
};

// This component stores all of the display details of an individual comment.
// Uses a card format, containing information pertaining to:
//  - Comment Author.
//  - Comment Content.
//  - Comment Like Count and Status.
export default function Comment({resourceId, commentId, author, comment, likecount, isLiked: initialIsLiked,}: CommentProps) {
  const router = useRouter();
  const [isLiked, setIsLiked] = useState(initialIsLiked);
  const [likeCount, setLikeCount] = useState(likecount);
  const [loading, setLoading] = useState(false);

    const handleLike = async () => {
      if (loading) return;

      setLoading(true);

      try {
        const { data: session } = await getSession();

        if (!session.session || !session.userId) {
          router.push("/account-management/login");
          return;
        }

        const { data: newLikeCount } = await toggleCommentLike(
          resourceId,
          commentId,
          session.userId
        );

        setIsLiked((current) => !current);
        setLikeCount(newLikeCount);
      } finally {
        setLoading(false);
      }
    };

  return (
  <div className="flex items-start justify-between gap-3 text-black rounded-lg border border-gray-200 p-3 sm:p-4">
    <div className="min-w-0 flex-1">
      <p className="text-[16px] font-semibold leading-5">{author}</p>
      <p className="mt-1 break-words text-[15px] leading-6 text-gray-700">
        {comment}
      </p>
    </div>

    <button
      type="button"
      onClick={() => void handleLike()}
      disabled={loading}
      aria-label={isLiked ? "Unlike comment" : "Like comment"}
      className="mt-0.5 inline-flex shrink-0 cursor-pointer items-center gap-1 rounded-full px-2 py-1 text-sm hover:bg-gray-100 disabled:opacity-50"
    >
      <img
        src={isLiked ? "/like-fill.png" : "/like-empty.png"}
        alt=""
        className="h-5 w-5 object-contain"
      />
      <span>{likeCount}</span>
    </button>
  </div>
);
}