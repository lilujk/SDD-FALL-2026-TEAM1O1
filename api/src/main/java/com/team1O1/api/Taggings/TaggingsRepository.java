package com.team1O1.api.Taggings;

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
 * Repository for {@link Tagging} entities, which link a tag to a resource.
 * Spring Data JPA builds the query methods from their names.
 */
@Repository
public interface TaggingsRepository extends JpaRepository<Tagging, Long> {
  // Find a tagging by tag Id
  /**
   * Finds all taggings that use a tag, which gives every resource with that tag.
   *
   * @param tagId the ID of the tag
   * @return the tag's taggings, or an empty list if no resource has it
   */
  List<Tagging> findByTagId(Long tagId);

  // Find all taggings with a specific resource ID
  /**
   * Finds all taggings on a resource, which gives every tag it has.
   *
   * @param resourceId the ID of the resource
   * @return the resource's taggings, or an empty list if it has no tags
   */
  List<Tagging> findByResourceId(Long resourceId);

  /**
   * Removes every tag from a resource. Runs in its own transaction.
   * The tags themselves aren't deleted.
   *
   * @param resourceId the ID of the resource
   */
  @Transactional
  void deleteByResourceId(Long resourceId);
}
