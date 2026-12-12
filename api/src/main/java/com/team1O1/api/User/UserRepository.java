package com.team1O1.api.User;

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
 * Repository for {@link User} entities.
 * Spring Data JPA builds the query methods from their names.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * Finds a user by their ID.
     *
     * @param id the ID of the user
     * @return the user, or null if none exists
     */
    User findById(long id);

    /**
     * Finds users with exactly the given username.
     *
     * @param username the username to match
     * @return the matching users, or an empty list if there are none
     */
    List<User> findByUsername(String username);
}
