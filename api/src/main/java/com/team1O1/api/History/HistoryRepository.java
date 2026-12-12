package com.team1O1.api.History;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

// Design pattern - Facade: This repository class provides a simplified interface to interact with
//	our database. Client code does not need to construct whole database queries and can instead use
//	one of these methods.
// Design pattern - Singleton: Spring Data JPA initializes one instance of this repository class to
//	interact with our database. All classes that use an instance of this will be using the same
//	reference in memory.
/**
 * Repository for History entities.
 * Spring Data JPA builds the query methods from their names.
 */
public interface HistoryRepository extends JpaRepository<History, Long> {

    /**
	 * Checks to see if a user has viewed a resource before, and returns the relevant History object
	 * 
	 * @param userId the user ID to check
	 * @param resourceId the resource to check
	 * @return an Optional object that stores the History object corresponding to the user's
	 * 	viewing of the resource, if it exists
	 */
    Optional<History> findByUserIdAndResourceId(Long userId, Long resourceId);

    /**
     * Returns the user's 20 most recently viewed resource, with the most recently viewed resources
     * first
     * 
     * @param userId the user ID to retrieve the entries from
     * @return a list of History elements
     */
    List<History> findTop20ByUserIdOrderByViewedDesc(Long userId);

    /**
     * Clears all items in a user's viewing history
     * 
     * @param userId the user whose history is to be deleted
     */
    @Transactional
    void deleteByUserId(Long userId);
}