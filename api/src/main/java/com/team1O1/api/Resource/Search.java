package com.team1O1.api.Resource;

/**
 * Request body for POST /resource/search. An empty field is ignored in the
 * search.
 */
public class Search {

    private String title;
    private String author;
    private String tags;

    /**
     * Creates an empty search. Used by Jackson to build the object from JSON.
     */
    public Search() {
    }

    /**
     * Creates a search with the given criteria.
     *
     * @param title  the exact title to search for, or empty to ignore it
     * @param author the username of the author to search for, or empty to ignore it
     * @param tags   comma-separated tag names to search for, or empty to ignore
     *               them
     */
    public Search(String title, String author, String tags) {
        this.title = title;
        this.author = author;
        this.tags = tags;
    }

    /**
     * Gets the tag names to search for.
     *
     * @return comma-separated tag names, or empty if tags aren't part of the search
     */
    public String getTag() {
        return this.tags;
    }

    /**
     * Gets the author to search for.
     *
     * @return the author's username, or empty if the author isn't part of the
     *         search
     */
    public String getAuthor() {
        return this.author;
    }

    /**
     * Gets the title to search for.
     *
     * @return the exact title, or empty if the title isn't part of the search
     */
    public String getTitle() {
        return this.title;
    }
}
