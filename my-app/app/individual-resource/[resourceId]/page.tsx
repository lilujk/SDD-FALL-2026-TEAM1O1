"use client";

import Link from "next/link";
import { useState, useEffect, useCallback } from "react";

import ResourceTag, { type ResourceTagProps } from "@/components/ResourceTag";

import Comment from "@/components/Comment";

import WriteCommentModal from "@/components/WriteCommentModal";

import { useParams, useRouter } from "next/navigation";

import { getResource, getUser, getSession, toggleLike, getLikeCount, getUserLikeStatus, deleteResource, postComment,getComments, captureView } from "../../lib/api.js";

type ResourceTagData = Pick<ResourceTagProps, "name" | "type">;

type Review = {
  author: string;
  comment: string;
  likecount: number;
};

/* This page creates the structure for individual resource pages across the site
 *  Each page follows this same layout, but contains details specific to that resource
 *  The following details are displayed on the page for each resource:
 *   - Resource name
 *   - Description
 *   - Author
 *   - Link
 *   - Like count
 *   - Relevant tags
 *   - Comments
 *  
 *  In addition to this, users are capable of liking resources, saving resources,
 *  and commenting on resources.
 */
export default function IndividualResource() {
  const { resourceId } = useParams<{ resourceId: string }>();
  const router = useRouter();

  // Initializing variables to capture the resource details and other needed status states
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [author, setAuthor] = useState("");
  const [link, setLink] = useState("");
  const [thumbnail, setThumbnail] = useState("");
  const [tags, setTags] = useState<ResourceTagData[]>([]);
  const [warnings, setWarnings] = useState<ResourceTagData[]>([]);
  const [medium, setMedium] = useState<ResourceTagData[]>([]);
  const [likes, setLikes] = useState(0);
  const [price, setPrice] = useState("");

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [checkingSession, setCheckingSession] = useState(true);

  const [isSaved, setIsSaved] = useState(false);
  const [isLiked, setIsLiked] = useState(false);

  const [canDelete, setCanDelete] = useState(false);

  // This is used for the comment-writing modal- keeping track of whether it is currently on screen or not
  const [reviewModalOpen, setReviewModalOpen] = useState(false);
  
  // Used for comments display
  const [visibleComments, setVisibleComments] = useState<Review[]>([]);
  const [reviewCount, setReviewCount] = useState(0);

  // This function is used to pull comments that belong to this particular resource and display them
  const loadComments = useCallback(async () => {
    const { data } = await getComments(resourceId);
    const rows = data.commentId ?? [];

    const loaded = await Promise.all(
      rows.map(async (row: { userId: number; commentContent: string }) => {
        const { data: user } = await getUser(row.userId);

        return {
          author: user.username,
          comment: row.commentContent,
          likecount: 0,
        };
      })
    );

    setVisibleComments(loaded);
    setReviewCount(loaded.length);
}, [resourceId]);

  // This function models the flow of a user attempting to leave a comment
  async function addReview(comment: string) {
    try {
      const { session, userId } = await checkSession();

      // The user must be signed in to leave a comment; if they are not, redirect them to log in
      if (!session || !userId) {
        router.push("/account-management/login");
        return;
      }

      // If user is signed in and attempted to submit, send the comment to the database to be saved
      await postComment(resourceId, {
        userId: Number(userId),
        commentContent: comment,
        parentId: 0,
      });

      // Refresh the comments, and close the "Leave a comment" model
      await loadComments();
      setReviewModalOpen(false);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not post review.");
    }
  }

  // Helper function; used to verify that the user is signed in throughout various actions on the page
  const checkSession = async (): Promise<{ session: boolean; userId?: string }> => {
    try {
      const { data } = await getSession();
      return { session: data.session === true, userId: data.userId };
    } catch {
      return { session: false };
    }
  };

  // Loads comments upon page render
  useEffect(() => {
    loadComments().catch((err) => {
      setError(err instanceof Error ? err.message : "Could not load reviews.");
    });
  }, [loadComments]);

  // Obtains and loads resource details upon page render
  useEffect(() => {
    let cancelled = false;

    (async () => {
      try {
        // Fetch information about the requested resource and the user signed in (or not signed in)
        const { data: resource } = await getResource(resourceId);
        const { data: user } = await getUser(resource.userId);
        if (cancelled) return;

        console.log(resource);
        console.log(user);

        try {
          const { session, userId } = await checkSession();
          if (cancelled) return;

          setCanDelete(
            session && !!userId && String(userId) === String(resource.userId)
          );

          if (session && userId) {
            await captureView(userId, resourceId);
          }
        } catch (err) {
          console.error("Could not record resource history:", err);
        }

        // Fill in the information on the page with what was received from the resource database record
        setTitle(resource.title);
        setDescription(resource.description);
        setAuthor(user.username);
        setLink(resource.link);
        setThumbnail(resource.thumbnail);
        setTags(resource.tags ?? []);
        setWarnings(resource.warnings ?? []);
        setMedium(resource.medium ?? []);
        setTitle(resource.title);
        setPrice(resource.price);

        try {
          const { session, userId } = await checkSession();

          // If the user is signed in, get the status of whether or not they liked this resource and display it correspondingly
          if (session && userId) {
            const { data: liked } = await getUserLikeStatus(resourceId, userId);
            if (!cancelled) setIsLiked(liked);
          } else if (!cancelled) {
            setIsLiked(false);
          }
        } catch (err) {
          console.error("Could not load like status:", err);
        }

        // Regardless of whether the user is signed in or not, fetch the like count and display it
        try {
          const { data: likeCount } = await getLikeCount(resourceId);
          if (!cancelled) setLikes(likeCount);
        } catch (err) {
          console.error("Could not load like count:", err);
        }
      } catch (err) {
        if (cancelled) return;
        setError(err instanceof Error ? err.message : "Failed to load resource");
      } finally {
        if (!cancelled) setCheckingSession(false);
      }
    })();

    return () => {
      cancelled = true;
    };

  }, [resourceId]);

  // This handler is called whenever the user clicks on the thumbs up button to toggle like/unlike
  const handleLike = async () => {
    if (loading) return;

    setError("");
    setLoading(true);

    try {
      // Need to verify that user is signed in to perform a like/unlike
      const { session, userId } = await checkSession();

      // If user is not signed in, redirect them to login
      if (!session || !userId) {
        router.push("/account-management/login");
        return;
      }

      // Perform the like action to the database
      const { data: newLikeCount } = await toggleLike(resourceId, userId);

      // Update the display for the new like status
      setIsLiked((current) => !current);
      setLikes(newLikeCount);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not update like.");
    } finally {
      setLoading(false);
    }
  };

// This allows a user to delete this resource
const handleDelete = async () => {
  setError("");
  setLoading(true);

  try {
    const { session } = await checkSession();

    // User must be signed in to perform a delete
    if (!session) {
      router.push("/account-management/login");
      return;
    }

    // Perform the delete and then redirect the user to the search page afterward
    await deleteResource(resourceId);
    router.replace("/explore");
  } catch (err) {
    setError(err instanceof Error ? err.message : "Could not delete resource.");
  } finally {
    setLoading(false);
  }
};

// Handles opening the comment-writing Modal
const handleLeaveReview = async () => {
  const { session } = await checkSession();

  // If the user is not signed in, redirect them to log in, otherwise the modal can open to allow the user to write
  if (!session) {
    router.push("/account-management/login");
    return;
  }

  setReviewModalOpen(true);
};

  return <div className="mx-auto max-w-5xl px-4 py-6">
  
  <div className="flex flex-row justify-between">
    <Link href="/explore" className="text-black py-2 px-5 border-1 border-solid rounded-sm">← Back to search</Link>
    {error && <p className="text-red-600">{error}</p>}
    {/* Delete resource button */}
    {canDelete && (
      <button
        type="button"
        onClick={handleDelete}
        disabled={loading}
        aria-label="Delete resource"
        className="h-8 w-8 cursor-pointer disabled:opacity-50"
      >
        <img src="/trash.png" alt="" className="h-full w-full object-contain" />
      </button>
    )}
  </div>

  <div className="mt-6 h-64 rounded-xl overflow-hidden bg-neutral-900">
    <img src="/zentangle.jpg" alt="Poline" className="h-full w-full object-cover"/> {/* Cover image - temporarily set manually */}
  </div>

{/* Save resource (to folder) button */}
  <div className="mt-4 flex items-center gap-4 text-black">
    <h1 className="text-3xl mt-2">{title}</h1>
    <button
      type="button"
      onClick={() => setIsSaved((current) => !current)}
      aria-label={isSaved ? "Unsave resource" : "Save resource"}
      className="shrink-0 cursor-pointer mt-2"
    >
      <img src={isSaved ? "/bookmark-fill.png" : "/bookmark-empty.png"} alt="Save Resource" className="h-8 w-8 object-contain" />
    </button>
  </div>

  {/* Tags display */}
  <div className="mt-6 grid grid-cols-1 gap-8 md:grid-cols-[280px_minmax(0,1fr)]">
    <div className="space-y-8">
      <div>
        <h2 className="text-black font-bold">TAGS</h2>
        <div className="mt-2 flex flex-wrap gap-2">
          {tags.map((tag) => (
            <ResourceTag key={`tag-${tag.name}`} name={tag.name} type={tag.type} />
          ))}

          {medium.map((medium) => (
            <ResourceTag
              key={`media-${medium.name}`}
              name={medium.name}
              type={medium.type}
            />
          ))}

          {price && (
            <ResourceTag key="price" name={price} type="price" />
          )}

          {warnings.map((warning) => (
            <ResourceTag
              key={`warning-${warning.name}`}
              name={warning.name}
              type={warning.type}
            />
          ))}
        </div>
      </div>

      {/* Like count */}
      <div>
        <h2 className="text-black font-bold">RATING</h2>
        <div className="flex flex-row mt-2">
          <button
            type="button"
            onClick={handleLike}
            aria-label={isLiked ? "Unlike resource" : "Like resource"}
            className="shrink-0 cursor-pointer"
          >
          <img src={isLiked ? "/like-fill.png" : "/like-empty.png"} alt="Like Resource" className="h-8 w-8 object-contain"/>
          </button>
          <p className="text-black mt-1 ml-1">{likes}</p>
        </div>
      </div>

      <div>
        <h2 className="text-black font-bold">SHARED BY</h2>
        <p className="text-black mt-1">@{author}</p>
      </div>
    </div>

    <div className="space-y-8">
      <div>
        <h2 className="text-black font-bold">DESCRIPTION</h2>
        <p className="text-black mt-2">{description}</p>
      </div>

      <div>
        <h2 className="text-black font-bold">URL</h2>
        <div className="mt-1 flex flex-row">
          <img src="/link.png" alt="Link" className="h-6 w-6 object-contain mt-2"/>
          <Link href={link} className="text-sky-500 p-2">{link}</Link>
        </div>
      </div>

      {/* Comment section */}
      <div className="flex flex-col mb-10">
        <h2 className="text-black font-bold">WHAT PEOPLE ARE SAYING</h2>
        <div className="my-4 flex flex-row justify-between align-items">
          <p className="underline text-black mt-1">{reviewCount} reviews</p>
          <button
            type="button"
            onClick={handleLeaveReview}
            className="cursor-pointer rounded-sm border border-solid px-6 py-2 text-black"
          >
            Leave a review 🖉
          </button>
        </div>
        <div className="mt-2 flex flex-col gap-2">
          {visibleComments.map((comment, index) => (
            <Comment
              key={`${comment.author}-${index}`}
              author={comment.author}
              comment={comment.comment}
              likecount={comment.likecount}
            />
          ))}
        </div>
      </div>
    </div>
  </div>
  {reviewModalOpen && (
    <WriteCommentModal
      onSubmit={addReview}
      onClose={() => setReviewModalOpen(false)}
    />
  )}
</div>
}