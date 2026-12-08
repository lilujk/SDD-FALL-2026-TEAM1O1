package com.team1O1.api.CommentLikes;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface CommentLikeRepository extends JpaRepository<CommentLike, Long> {

  // All likes by one user
  List<CommentLike> findByUserId(Long userId);

  // All likes on one comment
  List<CommentLike> findByCommentId(Long commentId);

  // Has this user already liked this comment?
  boolean existsByCommentIdAndUserId(Integer commentId, Long userId);

  // Like count for a comment
  long countByCommentId(Integer commentId);

  // Unlike
  @Transactional
  void deleteByCommentIdAndUserId(Integer commentId, Long userId);
}