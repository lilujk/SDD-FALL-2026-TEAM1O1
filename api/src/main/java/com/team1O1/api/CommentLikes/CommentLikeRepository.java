package com.team1O1.api.CommentLikes;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

// Design pattern - Facade: This repository class provides a simplified interface to interact with
//	our database. Client code does not need to construct whole database queries and can instead use
//	one of these methods.
// Design pattern - Singleton: Spring Data JPA initializes one instance of this repository class to
//	interact with our database. All classes that use an instance of this will be using the same
//	reference in memory.
/**
 * Repository for CommentLike entities, which record that a user liked a
 * comment.
 * Spring Data JPA builds the query methods from their names.
 */
@Repository
public interface CommentLikeRepository extends JpaRepository<CommentLike, Long> {

  // All likes by one user
  /**
   * Finds all likes made by a user.
   *
   * @param userId the ID of the user
   * @return the user's likes, or an empty list if they have none
   */
  List<CommentLike> findByUserId(Long userId);

  // All likes on one comment
  /**
   * Finds all likes on a comment.
   *
   * @param commentId the ID of the comment
   * @return the comment's likes, or an empty list if it has none
   */
  List<CommentLike> findByCommentId(Long commentId);

  // Has this user already liked this comment?
  /**
   * Checks whether a user has already liked a comment.
   *
   * @param commentId the ID of the comment
   * @param userId    the ID of the user
   * @return true if the user has liked the comment, otherwise false
   */
  boolean existsByCommentIdAndUserId(Integer commentId, Long userId);

  // Like count for a comment
  /**
   * Counts the likes on a comment.
   *
   * @param commentId the ID of the comment
   * @return the number of likes
   */
  long countByCommentId(Integer commentId);

  // Unlike
  /**
   * Removes a user's like from a comment. Runs in its own transaction.
   * Does nothing if the user hasn't liked the comment.
   *
   * @param commentId the ID of the comment
   * @param userId    the ID of the user
   */
  @Transactional
  void deleteByCommentIdAndUserId(Integer commentId, Long userId);
}