package com.team1O1.api.Folder;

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
 * Repository for Folder entities.
 * Spring Data JPA builds the query methods from their names.
 */
@Repository
public interface FolderRepository extends JpaRepository<Folder, Integer> {
	/**
	 * Finds a folder by its database ID.
	 *
	 * @param id the folder's database ID
	 * @return the folder, or null if none exists
	 */
	Folder findById(long id);

	/**
	 * Finds one of a user's folders by its number among that user's folders.
	 *
	 * @param id     the folder's number among the user's folders
	 * @param userId the ID of the user who owns the folder
	 * @return the folder, or null if none exists
	 */
	Folder findByNumberAndUserId(long id, long userId);

	/**
	 * Finds all folders owned by a user.
	 *
	 * @param userId the ID of the user
	 * @return the user's folders, or an empty list if they have none
	 */
	List<Folder> findByUserId(Long userId);

	/**
	 * Counts the folders owned by a user.
	 *
	 * @param id the ID of the user
	 * @return the number of folders the user owns
	 */
	Long countByUserId(long id);
}
