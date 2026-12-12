package com.team1O1.api.Resource;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Design pattern - Facade: This repository class provides a simplified interface to interact with
//	our database. Client code does not need to construct whole database queries and can instead use
//	one of these methods.
// Design pattern - Singleton: Spring Data JPA initializes one instance of this repository class to
//	interact with our database. All classes that use an instance of this will be using the same
//	reference in memory.
/**
 * Repository for Resource entities.
 * Spring Data JPA builds most query methods from their names; tag lookups use a
 * native SQL query
 * on the taggings and tags tables.
 */
public interface ResourceRepository extends JpaRepository<Resource, Long> {
    /**
     * Finds a resource by its ID.
     *
     * @param id the ID of the resource
     * @return the resource, or null if none exists
     */
    Resource findById(long id);

    /**
     * Find all resources posted by a given user.
     *
     * @param id the ID of the author
     * @return a list of resources by the user
     */
    List<Resource> findByUserId(long id);

    /**
     * Finds all resources that match a given title.
     *
     * @param title the title of the resource
     * @return a list of resources that match the title
     */
    List<Resource> findByTitle(String title);

    /**
     * Finds the IDs of resources tagged with any of the given tag names.
     *
     * @param names the tag names to match
     * @return the IDs of the matching resources, without duplicates
     */
    @Query(value = "SELECT DISTINCT x.resource_id FROM taggings x JOIN tags t ON t.id = x.tag_id WHERE t.name IN (:names)", nativeQuery = true)
    List<Number> findIdsWithTags(@Param("names") Collection<String> names);

}