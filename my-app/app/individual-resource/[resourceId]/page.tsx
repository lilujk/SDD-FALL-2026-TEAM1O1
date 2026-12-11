"use client";

import Link from "next/link";
import { useState, useEffect, useCallback } from "react";

import ResourceTag, { type ResourceTagProps } from "@/components/ResourceTag";

import Comment from "@/components/Comment";

import WriteCommentModal from "@/components/WriteCommentModal";

import { useParams, useRouter } from "next/navigation";

import { getResourceDisplayTags } from "@/app/lib/resourceTags";

import { getResource, getUser, getSession, getUserFolders, getResourceFolderStatus, postUserFolder, addResourceToFolder, toggleLike, getLikeCount, getUserLikeStatus, deleteResource, postComment, getComments, captureView, getCommentLikeCount, getTag, getUserCommentLikeStatus } from "../../lib/api.js";

import ErrorBanner from "@/components/ErrorBanner";

type ResourceTagData = Pick<
  ResourceTagProps,
  "name" | "type" | "id" | "isReal"
>;

type Review = {
  commentId: number;
  author: string;
  comment: string;
  likecount: number;
  isLiked: boolean;
};

type SavedFolder = {
  userId: number;
  title: string;
  folderNumber: number;
};

const accessToPrice: Record<number, string> = {
  0: "Free",
  1: "Free with Registration",
  2: "Freemium",
  3: "Premium",
};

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

const mediumNameById = Object.fromEntries(
  Object.entries(mediumMappings).map(([name, id]) => [id, name])
) as Record<number, string>;

// This page creates the structure for individual resource pages across the site.
// Each page follows this same layout, but contains details specific to that resource.
// The following details are displayed on the page for each resource:
//   - Resource name
//   - Description
//   - Author
//   - Link
//   - Like count
//   - Relevant tags
//   - Comments
//   
// In addition to this, users are capable of liking resources, saving resources, and commenting on resources.
export default function IndividualResource() {
  const { resourceId } = useParams<{ resourceId: string }>();
  const router = useRouter();

  // Initializing variables to capture the resource details and other needed status states.
  const [title, setTitle] = useState("");
  const [description, setDescription] = useState("");
  const [author, setAuthor] = useState("");
  const [link, setLink] = useState("");
  const [thumbnail, setThumbnail] = useState("");
  const [displayTags, setDisplayTags] = useState<ResourceTagProps[]>([]);
  const [likes, setLikes] = useState(0);

  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const [checkingSession, setCheckingSession] = useState(true);

  const [isSaved, setIsSaved] = useState(false);
  const [isLiked, setIsLiked] = useState(false);

  const [canDelete, setCanDelete] = useState(false);

  // This is used for the comment-writing modal - keeping track of whether it is currently on screen or not.
  const [reviewModalOpen, setReviewModalOpen] = useState(false);
  
  // Used for comments display.
  const [visibleComments, setVisibleComments] = useState<Review[]>([]);
  const [reviewCount, setReviewCount] = useState(0);

  const [saveMenuOpen, setSaveMenuOpen] = useState(false);
  const [saveUserId, setSaveUserId] = useState<string>();
  const [folders, setFolders] = useState<SavedFolder[]>([]);
  const [savedFolderNumbers, setSavedFolderNumbers] = useState<number[]>([]);
  const [newFolderTitle, setNewFolderTitle] = useState("");
  const [saveBusy, setSaveBusy] = useState(false);
  const [saveError, setSaveError] = useState("");
  const [createFolderOpen, setCreateFolderOpen] = useState(false);
  const [hasInitializedSaveMenu, setHasInitializedSaveMenu] = useState(false);

  const defaultFolder = folders.find((folder) => folder.folderNumber === 0);

  // Function responsible for opening the folders list and setting up the save buttons.
  async function handleOpenSaveMenu() {
    if (saveMenuOpen) {
      setSaveMenuOpen(false);
      return;
    }

    setSaveBusy(true);
    setSaveError("");
    setFolders([]);
    setNewFolderTitle("");
    setCreateFolderOpen(false);
    

    try {
      const { session, userId } = await checkSession();
      if (!session || !userId) {
        router.push("/account-management/login");
        return;
      }

      setSaveUserId(userId);
      setSaveMenuOpen(true);
      setCreateFolderOpen(false);
      

      const [{ data: statusData }, { data: folderData }] = await Promise.all([
        getResourceFolderStatus(userId, resourceId),
        getUserFolders(userId),
      ]);

      const userFolders: SavedFolder[] = folderData.folders;
      const defaultFolder = userFolders.find((folder) => folder.folderNumber === 0);

      if (!defaultFolder) {
        throw new Error("Could not find your Saved Resources folder.");
      }

      const savedNumbers: number[] = (statusData.folders ?? []).map(
        (folder: { folderNumber: number }) => folder.folderNumber
      );

      if (!hasInitializedSaveMenu && savedNumbers.length === 0) {
        await addResourceToFolder(userId, defaultFolder.folderNumber, resourceId);
        savedNumbers.push(defaultFolder.folderNumber);
      }

      setHasInitializedSaveMenu(true);

      setSavedFolderNumbers([...new Set(savedNumbers)]);
      setFolders(userFolders);
      setIsSaved(savedNumbers.length > 0);
    } catch {
      setSaveError("We couldn't load your folders. Please try again.");
    } finally {
      setSaveBusy(false);
    }
  }

  // Function responsible for handling changes in the save status of folders for a resource.
  async function handleFolderCheckboxChange(
    folderNumber: number,
    checked: boolean
  ) {
    if (!saveUserId || saveBusy) return;

    setSaveBusy(true);
    setSaveError("");

    try {
      await addResourceToFolder(saveUserId, folderNumber, resourceId);

      const updatedNumbers = checked
        ? [...new Set([...savedFolderNumbers, folderNumber])]
        : savedFolderNumbers.filter((number) => number !== folderNumber);

      setSavedFolderNumbers(updatedNumbers);
      setIsSaved(updatedNumbers.length > 0);
    }  catch {
      setSaveError("We couldn't update this folder. Please try again.");
    } finally {
      setSaveBusy(false);
    }
  }

  async function handleCreateFolder() {
    const title = newFolderTitle.trim();
    if (!saveUserId || !title || saveBusy) return;

    setSaveBusy(true);
    setSaveError("");

    try {
      const previousFolderIds = new Set(folders.map((folder) => folder.folderNumber));

      await postUserFolder(saveUserId, {
        title,
        userId: Number(saveUserId),
        description: "",
        number: 0,
      });

      // Clear the name once the POST succeeds so a refresh failure doesn't leave the same folder ready to submit again.
      setNewFolderTitle("");

      const { data } = await getUserFolders(saveUserId);
      const updatedFolders: SavedFolder[] = data.folders;
      setFolders(updatedFolders);

      const createdFolder = updatedFolders.find(
        (folder) => folder.title === title && !previousFolderIds.has(folder.folderNumber)
      );

      setCreateFolderOpen(false);
    } catch {
      setSaveError("Could not create the folder or refresh the folder list. Please try again.");
    } finally {
      setSaveBusy(false);
    }
  }

  // This function is used to pull comments that belong to this particular resource and display them.
  const loadComments = useCallback(async () => {
    const { data } = await getComments(resourceId);
    const rows = data.commentId ?? [];

    const { session, userId } = await checkSession();

    const loaded = await Promise.all(
      rows.map(async (row: {
        id: number;
        userId: number;
        commentContent: string;
      }) => {
        const [{ data: user }, { data: likecount }] = await Promise.all([
          getUser(row.userId),
          getCommentLikeCount(resourceId, row.id),
        ]);

        const isLiked =
          session && userId
            ? await getUserCommentLikeStatus(resourceId, row.id, userId)
                .then(({ data }) => data)
            : false;

        return {
          commentId: row.id,
          author: user.username,
          comment: row.commentContent,
          likecount,
          isLiked,
        };
      })
    );

    setVisibleComments(loaded);
    setReviewCount(loaded.length);
  }, [resourceId]);

  // This function models the flow of a user attempting to leave a comment.
  async function addReview(comment: string) {
    try {
      const { session, userId } = await checkSession();

      // The user must be signed in to leave a comment; if they are not, redirect them to log in.
      if (!session || !userId) {
        router.push("/account-management/login");
        return;
      }

      // If user is signed in and attempted to submit, send the comment to the database to be saved.
      await postComment(resourceId, {
        userId: Number(userId),
        commentContent: comment,
        parentId: 0,
      });

      // Refresh the comments, and close the "Leave a comment" model.
      await loadComments();
      setReviewModalOpen(false);
    } catch {
      setError("We couldn't post your comment. Please try again.");
    }
  }

  // Helper function; used to verify that the user is signed in throughout various actions on the page.
  const checkSession = async (): Promise<{ session: boolean; userId?: string }> => {
    try {
      const { data } = await getSession();
      return { session: data.session === true, userId: data.userId };
    } catch {
      return { session: false };
    }
  };

  // Loads comments upon page render.
  useEffect(() => {
    loadComments().catch(() => {
      setError("We couldn't load comments for this resource. Please try again.");
    });
  }, [loadComments]);

  // Obtains and loads resource details upon page render.
  useEffect(() => {
    let cancelled = false;

    (async () => {
      try {
        // Fetch information about the requested resource and the user signed in (or not signed in).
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

        // Fill in the information on the page with what was received from the resource database record.
        setTitle(resource.title);
        setDescription(resource.description);
        setAuthor(user.username);
        setLink(resource.link);
        setThumbnail(resource.thumbnail);
        
        const resolvedTags = await getResourceDisplayTags(resource);

        if (cancelled) return;
        setDisplayTags(resolvedTags);
        
        setTitle(resource.title);

        try {
          const { session, userId } = await checkSession();

          // If the user is signed in, get the status of whether or not they liked this resource and display it correspondingly.
          if (session && userId) {
            const { data: liked } = await getUserLikeStatus(resourceId, userId);
            if (!cancelled) setIsLiked(liked);
          } else if (!cancelled) {
            setIsLiked(false);
          }
        } catch (err) {
          console.error("Could not load like status:", err);
        }

        // Regardless of whether the user is signed in or not, fetch the like count and display it.
        try {
          const { data: likeCount } = await getLikeCount(resourceId);
          if (!cancelled) setLikes(likeCount);
        } catch (err) {
          console.error("Could not load like count:", err);
        }
      } catch {
        if (cancelled) return;
        setError("We couldn't load this resource. Please refresh the page and try again.");
      } finally {
        if (!cancelled) setCheckingSession(false);
      }
    })();

    return () => {
      cancelled = true;
    };

  }, [resourceId]);

  // This handler is called whenever the user clicks on the thumbs up button to toggle like/unlike.
  const handleLike = async () => {
    if (loading) return;

    setError("");
    setLoading(true);

    try {
      // Need to verify that user is signed in to perform a like/unlike.
      const { session, userId } = await checkSession();

      // If user is not signed in, redirect them to login.
      if (!session || !userId) {
        router.push("/account-management/login");
        return;
      }

      // Perform the like action to the database.
      const { data: newLikeCount } = await toggleLike(resourceId, userId);

      // Update the display for the new like status.
      setIsLiked((current) => !current);
      setLikes(newLikeCount);
    } catch {
      setError("We couldn't update your like. Please try again.");
    } finally {
      setLoading(false);
    }
  };

// This allows a user to delete this resource.
const handleDelete = async () => {
  setError("");
  setLoading(true);

  try {
    const { session } = await checkSession();

    // User must be signed in to perform a delete.
    if (!session) {
      router.push("/account-management/login");
      return;
    }

    // Perform the delete and then redirect the user to the search page afterward.
    await deleteResource(resourceId);
    router.replace("/explore");
  } catch {
    setError("We couldn't delete this resource. Please try again.");
  } finally {
    setLoading(false);
  }
};

// Handles opening the comment-writing Modal.
const handleLeaveReview = async () => {
  const { session } = await checkSession();

  // If the user is not signed in, redirect them to log in, otherwise the modal can open to allow the user to write.
  if (!session) {
    router.push("/account-management/login");
    return;
  }

  setReviewModalOpen(true);
};

  return <div className="mx-auto max-w-5xl px-4 py-6">
  
  <div className="flex flex-row justify-between">
    <Link href="/explore" className="text-black py-2 px-5 border-1 border-solid rounded-sm">← Back to search</Link>
    {error && (
      <div className="mx-4 my-4">
        <ErrorBanner message={error} />
      </div>
    )}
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
    <div
      className="relative mt-2 shrink-0"
      onKeyDown={(event) => {
        if (event.key === "Escape" && !saveBusy) {
          setSaveMenuOpen(false);
          event.currentTarget.querySelector("button")?.focus();
        }
      }}
    >
      <button
        type="button"
        onClick={handleOpenSaveMenu}
        disabled={saveBusy}
        aria-label={isSaved ? "Manage saved folders" : "Save resource"}
        aria-expanded={saveMenuOpen}
        className="cursor-pointer disabled:opacity-50"
      >
        <img
          src={isSaved ? "/bookmark-fill.png" : "/bookmark-empty.png"}
          alt=""
          className="h-8 w-8 object-contain"
        />
      </button>

      {saveMenuOpen && !createFolderOpen && (
        <section
          aria-label="Save to folders"
          className="absolute right-0 top-full z-20 mt-2 w-[min(18rem,85vw)]
                    rounded-md border border-neutral-800 bg-white p-4
                    sm:left-0 sm:right-auto"
        >
          <div className="flex items-center justify-between gap-3">
            <h2 className="font-bold">Save to folders</h2>
            <button
              type="button"
              disabled={saveBusy}
              onClick={() => setSaveMenuOpen(false)}
              className="text-sm underline cursor-pointer"
            >
              Close
            </button>
          </div>

          {saveBusy && <p role="status" className="mt-2 text-sm">Working…</p>}
          {saveError && (
            <div className="mt-2">
              <ErrorBanner message={saveError} />
            </div>
          )}

          {defaultFolder && (
            <>
              <fieldset disabled={saveBusy} className="mt-3 grid max-h-48 gap-2 overflow-y-auto">
                <label className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    checked={savedFolderNumbers.includes(0)}
                    disabled={saveBusy}
                    onChange={(event) =>
                      void handleFolderCheckboxChange(0, event.currentTarget.checked)
                    }
                  />
                  Uncategorized Saved Resources
                </label>

                {folders
                  .filter((folder) => folder.folderNumber !== 0)
                  .map((folder, index) => {
                    return (
                      <label
                        key={`${folder.title}-${index}`}
                        className="flex items-center gap-2 break-all"
                      >
                        <input
                          type="checkbox"
                          checked={savedFolderNumbers.includes(folder.folderNumber)}
                          disabled={saveBusy}
                          onChange={(event) => {
                            void handleFolderCheckboxChange(
                              folder.folderNumber,
                              event.currentTarget.checked
                            );
                          }}
                        />
                        {folder.title}
                      </label>
                    );
                  })}
              </fieldset>

              <button
                type="button"
                disabled={saveBusy}
                onClick={() => {
                  setSaveError("");
                  setNewFolderTitle("");
                  setCreateFolderOpen(true);
                }}
                className="mt-4 w-full rounded border border-neutral-800 bg-neutral-900 px-3 py-2 text-left text-white cursor-pointer hover:bg-neutral-800 disabled:opacity-50"              >
                + Create new folder
              </button>
            </>
          )}
        </section>
      )}
      {saveMenuOpen && createFolderOpen && (
        <section
          aria-labelledby="create-folder-heading"
          className="absolute right-0 top-full z-20 mt-2 w-[min(18rem,85vw)]
                    rounded-md border border-neutral-800 bg-white p-4
                    sm:left-0 sm:right-auto"
        >
          <button
            type="button"
            disabled={saveBusy}
            onClick={() => {
              setSaveError("");
              setCreateFolderOpen(false);
            }}
            className="mb-3 text-sm underline"
          >
            ← Back to folders
          </button>

          <h2 id="create-folder-heading" className="font-bold">
            Create new folder
          </h2>

          <form
            className="mt-3 grid gap-2"
            onSubmit={(event) => {
              event.preventDefault();
              void handleCreateFolder();
            }}
          >
            <label htmlFor="new-folder-title" className="text-sm">
              Folder name
            </label>
            <input
              id="new-folder-title"
              autoFocus
              value={newFolderTitle}
              onChange={(event) => setNewFolderTitle(event.target.value)}
              disabled={saveBusy}
              className="w-full rounded border px-2 py-1"
            />

            {saveError && (
              <div className="mt-2">
                <ErrorBanner message={saveError} />
              </div>
            )}

            <button
              type="submit"
              disabled={saveBusy || !newFolderTitle.trim()}
              className="mt-1 rounded bg-black px-3 py-2 text-white disabled:opacity-50 cursor-pointer"
            >
              {saveBusy ? "Creating…" : "Create folder"}
            </button>
          </form>
        </section>
      )}
    </div>
  </div>

  {/* Tags display */}
  <div className="mt-6 grid grid-cols-1 gap-8 md:grid-cols-[280px_minmax(0,1fr)]">
    <div className="space-y-8">
      <div>
        <h2 className="text-black font-bold">TAGS</h2>
        <div className="mt-2 flex flex-wrap gap-2">
          {displayTags.map((tag, index) => (
            <ResourceTag
              key={`${tag.type}-${tag.id ?? tag.name}-${index}`}
              name={tag.name}
              type={tag.type}
              isReal={tag.isReal}
              id={tag.id}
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
          {visibleComments.map((comment) => (
            <Comment
              key={comment.commentId}
              resourceId={resourceId}
              commentId={comment.commentId}
              author={comment.author}
              comment={comment.comment}
              likecount={comment.likecount}
              isLiked={comment.isLiked}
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