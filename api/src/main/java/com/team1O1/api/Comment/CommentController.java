package com.team1O1.api.Comment;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.team1O1.api.CommentLikes.CommentLikeRepository;
import com.team1O1.api.CommentLikes.CommentLike;


/*
Routes:


 */
@RestController
@RequestMapping("/resource")
public class CommentController {
    // =================== Repositories ===============================
    @Autowired
    private CommentRepository commentRepository;
    @Autowired
    CommentLikeRepository commentLikeRepository;

    // =================== CommentView ==============================
    public record CommentView(
            @JsonProperty("ID") Integer id,
            Integer resource,
            Integer author,
            String comment,
            LocalDateTime posted) {
    }

    public record CommentList(
            @JsonProperty("commentId") List<Comment> commentId) {
    }
    // ======================== Routes ===============================
    //POST /resource/{resourceId}/comment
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

    //POST /resource/{resourceId}/comment/{commentId}/like/{userId}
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

    //GET /resource/{resourceId}/comment/{commentId}/like/{userId}
    @GetMapping(path = "{resourceId}/comment/{commentId}/like/{userId}")
    public ResponseEntity<Boolean> getCommentLike(@PathVariable Long resourceId, @PathVariable Integer commentId,
            @PathVariable Long userId) {
                return ResponseEntity.ok(commentLikeRepository.existsByCommentIdAndUserId(commentId, userId));
            }

    //GET /resource/{resourceId}/comment/{commentId}/like
    @GetMapping(path = "{resourceId}/comment/{commentId}/like")
        public ResponseEntity<Long> getCommentLikeCount(@PathVariable Long resourceId, @PathVariable Integer commentId) {
            return ResponseEntity.ok(commentLikeRepository.countByCommentId(commentId));
        }


    // /** DELETE resource/{resourceId}/comment/{commentID}. Requires login; 403 unless you wrote the
    // comment. */
    @DeleteMapping("{resourceId}/comment/{commentId}")
    public ResponseEntity<String> delete(@PathVariable("commentId") Integer commentId) {
        if (!commentRepository.existsById(commentId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Resource not found");
        }

        commentRepository.deleteById(commentId);
        return ResponseEntity.status(HttpStatus.OK).body("Comment deleted");
    }
    // GET /c
    @GetMapping(path = "/{resourceId}/comment")
    public ResponseEntity<CommentList> getComments(@PathVariable Long resourceId) {
        CommentList c = new CommentList(commentRepository.findByResourceId(resourceId));
        return ResponseEntity.status(HttpStatus.OK).body(c);
    }

}