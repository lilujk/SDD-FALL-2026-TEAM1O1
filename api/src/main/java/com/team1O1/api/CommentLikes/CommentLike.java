package com.team1O1.api.CommentLikes;

import jakarta.persistence.*;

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

    public CommentLike() {
    }

    public CommentLike( Integer commentId,Long userId) {
        this.userId = userId;
        this.commentId = commentId;
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getCommentId() {
        return commentId;
    }

    public void setCommentId(Integer commentId) {
        this.commentId = commentId;
    }
}