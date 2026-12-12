package com.team1O1.api.Tag;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Design pattern - Facade: This repository class provides a simplified interface to interact with
//	our database. Client code does not need to construct whole database queries and can instead use
//	one of these methods.
// Design pattern - Singleton: Spring Data JPA initializes one instance of this repository class to
//	interact with our database. All classes that use an instance of this will be using the same
//	reference in memory.
/**
 * Repository for {@link Tag} entities.
 * Spring Data JPA builds the query methods from their names.
 */
@Repository
public interface TagRepository extends JpaRepository<Tag, Integer> {

    /**
     * Finds tags with exactly the given name.
     *
     * @param name the tag name to match
     * @return the matching tags, or an empty list if there are none
     */
    // Find a tag by its name
    List<Tag> findByName(String name);

    // Check whether a tag exists by name
    /**
     * Checks whether a tag with the given name exists.
     *
     * @param name the tag name to check
     * @return true if a tag has that name, otherwise false
     */
    boolean existsByName(String name);

    // Find all tags with a specific parent ID
    /**
     * Finds all tags that have a parent with the given ID
     *
     * @param parent the ID of the parent tag
     * @return a list of all tags that have the given tag as a parent
     */
    List<Tag> findByParent(Long parent);

}