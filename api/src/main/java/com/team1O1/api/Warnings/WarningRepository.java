package com.team1O1.api.Warnings;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Design pattern - Facade: This repository class provides a simplified interface to interact with
//	our database. Client code does not need to construct whole database queries and can instead use
//	one of these methods.
// Design pattern - Singleton: Spring Data JPA initializes one instance of this repository class to
// 	interact with our database. All classes that use an instance of this will be using the same
// 	reference in memory.
/**
 * Repository for {@link Warning} entities, which link a content-warning tag to
 * a resource.
 * Spring Data JPA builds the query methods from their names.
 */
@Repository
public interface WarningRepository extends JpaRepository<Warning, Long> {
  // Find a taggin by tag Id
  /**
   * Finds every resource link that uses a warning tag.
   *
   * @param tagId the ID of the warning tag
   * @return the warnings that use the tag, or an empty list if there are none
   */
  List<Warning> findByTagId(Long tagId);

  // Find all taggings with a specific resource ID
  /**
   * Finds all warnings on a resource.
   *
   * @param resourceId the ID of the resource
   * @return the resource's warnings, or an empty list if it has none
   */
  List<Warning> findByResourceId(Long resourceId);
}