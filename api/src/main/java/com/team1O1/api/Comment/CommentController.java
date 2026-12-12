package com.team1O1.api.Comment;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.team1O1.api.CommentLikes.CommentLikeRepository;
import com.team1O1.api.CommentLikes.CommentLike;

/**
 * REST controller for comments on a resource and likes on those comments.
 * All routes are under {@code /resource/{resourceId}/comment}.
 */
@RestController
@RequestMapping("/resource")
public class CommentController {
    // =================== Repositories ===============================
	// Design pattern - Dependency Injection: Spring Boot automatically generates
	// 	and injects each repository object via the @Autowired annotation
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    CommentLikeRepository commentLikeRepository;

    // =================== CommentView ==============================
    /**
     * Response body for a single comment.
     *
     * @param id       the comment's ID
     * @param resource the ID of the resource the comment belongs to
     * @param author   the ID of the user who wrote the comment
     * @param comment  the comment text
     * @param posted   when the comment was created
     */
    public record CommentView(
            @JsonProperty("ID") Integer id,
            Integer resource,
            Integer author,
            String comment,
            LocalDateTime posted) {
    }

    /**
     * Response body that wraps the comments on a resource.
     *
     * @param commentId the comments on the resource
     */
    public record CommentList(
            @JsonProperty("commentId") List<Comment> commentId) {
    }

    // ======================== Routes ===============================
    // POST /resource/{resourceId}/comment
    /**
     * Creates a comment on a resource.
     * POST /resource/{resourceId}/comment
     *
     * @param resourceId the ID of the resource being commented on
     * @param comment    the comment to save; its resource ID is set from the path
     * @return 201 Created with the saved comment
     */
    @PostMapping(path = "{resourceId}/comment", consumes = "application/json")
    public ResponseEntity<CommentView> postComment(@PathVariable int resourceId, @RequestBody Comment comment) {
        comment.setResourceId(resourceId);
        commentRepository.save(comment);
        CommentView created = new CommentView(comment.getId(),
                comment.getResourceId(),
                comment.getUserId(),
                comment.getCommentContent(),
                comment.getCreated());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // POST /resource/{resourceId}/comment/{commentId}/like/{userId}
    /**
     * Likes a comment for a user, or removes the like if the user already liked it.
     * POST /resource/{resourceId}/comment/{commentId}/like/{userId}
     *
     * @param resourceId the ID of the resource
     * @param commentId  the ID of the comment
     * @param userId     the ID of the user liking or unliking
     * @return 200 OK with the comment's new like count, or 404 if the comment
     *         doesn't exist
     */
    @PostMapping(path = "{resourceId}/comment/{commentId}/like/{userId}")
    public ResponseEntity<Long> likeComment(@PathVariable Long resourceId, @PathVariable Integer commentId,
            @PathVariable Long userId) {
        if (!commentRepository.existsById(commentId)) {
            return ResponseEntity.notFound().build();
        }
        if (!commentLikeRepository.existsByCommentIdAndUserId(commentId, userId)) { // no double-likes
            commentLikeRepository.save(new CommentLike(commentId, userId));
        } else {
            commentLikeRepository.deleteByCommentIdAndUserId(commentId, userId);
        }
        return ResponseEntity.ok(commentLikeRepository.countByCommentId(commentId));
    }

    // GET /resource/{resourceId}/comment/{commentId}/like/{userId}
    /**
     * Checks whether a user has liked a comment.
     * GET /resource/{resourceId}/comment/{commentId}/like/{userId}
     *
     * @param resourceId the ID of the resource
     * @param commentId  the ID of the comment
     * @param userId     the ID of the user
     * @return 200 OK with true if the user has liked the comment, otherwise false
     */
    @GetMapping(path = "{resourceId}/comment/{commentId}/like/{userId}")
    public ResponseEntity<Boolean> getCommentLike(@PathVariable Long resourceId, @PathVariable Integer commentId,
            @PathVariable Long userId) {
        return ResponseEntity.ok(commentLikeRepository.existsByCommentIdAndUserId(commentId, userId));
    }

    // GET /resource/{resourceId}/comment/{commentId}/like
    /**
     * Gets the number of likes on a comment.
     * GET /resource/{resourceId}/comment/{commentId}/like
     *
     * @param resourceId the ID of the resource (not used)
     * @param commentId  the ID of the comment
     * @return 200 OK with the like count
     */
    @GetMapping(path = "{resourceId}/comment/{commentId}/like")
    public ResponseEntity<Long> getCommentLikeCount(@PathVariable Long resourceId, @PathVariable Integer commentId) {
        return ResponseEntity.ok(commentLikeRepository.countByCommentId(commentId));
    }

    /**
     * Deletes a comment.
     * DELETE /resource/{resourceId}/comment/{commentId}
     *
     * @param commentId the ID of the comment to delete
     * @return 200 OK if the comment was deleted, or 404 if it doesn't exist
     */
    @DeleteMapping("{resourceId}/comment/{commentId}")
    public ResponseEntity<String> delete(@PathVariable("commentId") Integer commentId) {
        if (!commentRepository.existsById(commentId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Resource not found");
        }

        commentRepository.deleteById(commentId);
        return ResponseEntity.status(HttpStatus.OK).body("Comment deleted");
    }

    // GET /c
    /**
     * Gets all comments on a resource.
     * GET /resource/{resourceId}/comment
     *
     * @param resourceId the ID of the resource
     * @return 200 OK with the resource's comments
     */
    @GetMapping(path = "/{resourceId}/comment")
    public ResponseEntity<CommentList> getComments(@PathVariable Long resourceId) {
        CommentList c = new CommentList(commentRepository.findByResourceId(resourceId));
        return ResponseEntity.status(HttpStatus.OK).body(c);
    }

}