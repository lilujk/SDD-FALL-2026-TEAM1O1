package com.team1O1.api.SavedResource;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

// Design pattern - Facade: This repository class provides a simplified interface to interact with
//	our database. Client code does not need to construct whole database queries and can instead use
//	one of these methods.
// Design pattern - Singleton: Spring Data JPA initializes one instance of this repository class to
//	interact with our database. All classes that use an instance of this will be using the same
//	reference in memory.
/**
 * Repository for {@link SavedResource} entities, which record that a user saved
 * a resource to one
 * of their folders. Spring Data JPA builds the query methods from their names.
 */
@Repository
public interface SavedResourcedRepository extends JpaRepository<SavedResource, Long> {

  /**
   * Finds everything a user has saved to one folder.
   *
   * @param userId   the ID of the user
   * @param folderId the folder
   * @return the saved resources in the folder, or an empty list if it's empty
   */
  List<SavedResource> findByUserIdAndFolderId(Long userId, Long folderId);

  /**
   * Checks whether a user has saved a resource to any of their folders.
   *
   * @param userId     the ID of the user
   * @param resourceId the ID of the resource
   * @return true if the resource is in at least one of the user's folders,
   *         otherwise false
   */
  boolean existsByUserIdAndResourceId(Long userId, Long resourceId);

  /**
   * Finds every save of a resource across a user's folders.
   *
   * @param userId     the ID of the user
   * @param resourceId the ID of the resource
   * @return one entry for each folder the resource is saved in, or an empty list
   *         if there are none
   */
  List<SavedResource> findByUserIdAndResourceId(Long userId, Long resourceId);

  /**
   * Checks whether a user has saved a resource to a specific folder.
   *
   * @param userId     the ID of the user
   * @param resourceId the ID of the resource
   * @param folderId   the folder
   * @return true if the resource is saved in that folder, otherwise false
   */
  boolean existsByUserIdAndResourceIdAndFolderId(Long userId, Long resourceId, Long folderId);

  /**
   * Removes a resource from one of a user's folders. Runs in its own transaction.
   * Does nothing if the resource isn't saved there.
   *
   * @param resourceId the ID of the resource
   * @param userId     the ID of the user
   * @param folderId   the folder
   */
  @Transactional
  void deleteByResourceIdAndUserIdAndFolderId(Long resourceId, Long userId, Long folderId);
}