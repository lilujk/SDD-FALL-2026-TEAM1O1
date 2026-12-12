package com.team1O1.api.ResourceLikes;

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
 * Repository for ResourceLike entities, which record that a user liked
 * a resource.
 * Spring Data JPA builds the query methods from their names.
 */
@Repository
public interface ResourceLikeRepository extends JpaRepository<ResourceLike, Long> {

  // All likes by one user
  /**
   * Finds all likes made by a user.
   *
   * @param userId the ID of the user
   * @return the user's likes, or an empty list if they have none
   */
  List<ResourceLike> findByUserId(Long userId);

  // All likes on one resource
  /**
   * Finds all likes on a resource.
   *
   * @param resourceId the ID of the resource
   * @return the resource's likes, or an empty list if it has none
   */
  List<ResourceLike> findByResourceId(Long resourceId);

  // Has this user already liked this resource?
  /**
   * Checks whether a user has already liked a resource.
   *
   * @param resourceId the ID of the resource
   * @param userId     the ID of the user
   * @return true if the user has liked the resource, otherwise false
   */
  boolean existsByResourceIdAndUserId(Long resourceId, Long userId);

  // Like count for a resource
  /**
   * Counts the likes on a resource.
   *
   * @param resourceId the ID of the resource
   * @return the number of likes
   */
  long countByResourceId(Long resourceId);

  // Unlike
  /**
   * Removes a user's like from a resource. Runs in its own transaction.
   * Does nothing if the user hasn't liked the resource.
   *
   * @param resourceId the ID of the resource
   * @param userId     the ID of the user
   */
  @Transactional
  void deleteByResourceIdAndUserId(Long resourceId, Long userId);
}