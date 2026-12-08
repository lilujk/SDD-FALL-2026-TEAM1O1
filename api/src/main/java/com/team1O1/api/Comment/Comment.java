package com.team1O1.api.Comment;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * An object representing a comment on a resource posting. Stores the following information:
 * comment ID, the ID of the resource this was posted on, author ID, comment content, and comment
 * creation time
 */
@Entity
public class Comment {
    @Id 
    @GeneratedValue(strategy = GenerationType.AUTO) 
    @Column(name = "id", nullable = false, updatable = false)
    private Integer id;
    
    @Column(name = "resource_id", nullable = false)
    private Integer resourceId;

    @Column(name = "user_id", nullable = false)
    private Integer userId;

    @Column(name = "parent_id", nullable = true)
    private Integer parentId;

    @Column(name = "comment_content", nullable = false, columnDefinition = "TEXT")
    private String commentContent;

    @Column(name = "created", nullable = false)
    private LocalDateTime created;

    /**
     * Constructs a new Comment object with no set values
     */
    public Comment() {}

    /**
     * Constructs a new Comment object and sets the creation time to the time the method was
	 * executed at
     * @param userId the ID of the user that wrote this comment
     * @param commentContent the content of the comment
     * @param parentId the ID of this comment's parent comment, if applicable
     */
    public Comment(Integer userId, String commentContent,Integer parentId) {
        this.userId = userId;
        this.commentContent = commentContent;
        this.created = LocalDateTime.now();
        this.parentId = parentId;
    }

    /**
     * Returns the comment's unique ID number
     * @return the comment ID
     */
    public Integer getId() { return id; }
    
    /**
     * Sets the comment's ID to the provided value
     * @param id the new comment ID
     */
    public void setId(Integer id) { this.id = id; }

    /**
     * Returns the ID of the resource posting this comment was posted under
     * @return the resource ID of the posting this comment is under
     */
    
    public Integer getResourceId() { return resourceId; }
    /**
     * Changes the resource this comment is under to the one referenced by the provided ID
     * @param resourceId the new resource's ID
     */
    public void setResourceId(Integer resourceId) { this.resourceId = resourceId; }

    /**
     * Returns the ID of the user who posted this comment
     * @return the author's user ID
     */
    public Integer getUserId() { return userId; }
    
    /**
     * Sets the author of the comment to the user with the provided ID
     * @param userId the user ID of the new user
     */
    public void setUserId(Integer userId) { this.userId = userId; }

    /**
     * Returns the comment ID of the parent to this comment; returns {@code null} if this comment
     * has no parent comment
     * @return the comment ID of the parent comment
     */
    public Integer getParentId() { return parentId; }
    
    /**
     * Sets this comment's parent comment to the comment with the provided ID
     * @param parentId the comment ID of the new comment
     */
    public void setParentId(Integer parentId) { this.parentId = parentId; }

    /**
     * Returns the comment's text content
     * @return the comment text
     */
    public String getCommentContent() { return commentContent; }
    
    /**
     * Sets this comment's text content
     * @param commentContent the new text content
     */
    public void setCommentContent(String commentContent) { this.commentContent = commentContent; }

    /**
     * Returns a {@link LocalDateTime} object representing the comment's creation time
     * @return an object representing the time the comment was created
     */
    public LocalDateTime getCreated() { return created; }
    
    /**
     * Sets the comment's time of creation to the provided value
     * @param created the new comment creation time
     */
    public void setCreated(LocalDateTime created) { this.created = created; }
}
