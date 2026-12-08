package com.team1O1.api.CommentLikes;

import jakarta.persistence.*;

/**
 * An object that represents a like by a user on a specific comment
 */
@Entity
@Table(name = "likes_comments")
public class CommentLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // was AUTO
    @Column(name = "like_comment_id")
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "comment_id", nullable = false, updatable = false)
    private Integer commentId;

    /**
     * Constructs an empty object
     */
    public CommentLike() {
    }

    /**
     * Constructs a new CommentLike object
     * @param commentId the comment that was liked
     * @param userId the user that liked the comment
     */
    public CommentLike( Integer commentId,Long userId) {
        this.userId = userId;
        this.commentId = commentId;
    }

    /**
     * Returns this object's unique ID
     * @return this object's ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the ID of the user that liked the comment
     * @return the user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the user that liked the comment to the user with the provided ID
     * @param userId the new user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Returns the ID of the liked comment
     * @return the comment ID
     */
    public Integer getCommentId() {
        return commentId;
    }

    /**
     * Sets the comment that was liked to the comment with the provided ID
     * @param commentId the new comment ID
     */
    public void setCommentId(Integer commentId) {
        this.commentId = commentId;
    }
}