package com.team1O1.api.Comment;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

// Design pattern - Facade: This repository class provides a simplified interface to interact with
// 	our database. Client code does not need to construct whole database queries and can instead use
// 	one of these methods.
// Design pattern - Singleton: Spring Data JPA initializes one instance of this repository class to
//	interact with our database. All classes that use an instance of this will be using the same
//	reference in memory.
/**
 * Repository for Comment entities.
 * Spring Data JPA builds the query methods from their names.
 */
@Repository
public interface CommentRepository extends JpaRepository<Comment, Integer> {
    /**
     * Finds all comments on a resource.
     *
     * @param resourceId the ID of the resource
     * @return the resource's comments, or an empty list if it has none
     */
    List<Comment> findByResourceId(Long resourceId);

    /**
     * Finds all comments written by a user.
     *
     * @param userId the ID of the user
     * @return the user's comments, or an empty list if they have none
     */
    List<Comment> findByUserId(Long userId);

    /**
     * Finds all comments that are children of a given comment.
     *
     * @param parentId the parent comment's ID
     * @return the comment's children, or an empty list if they have none
     */
    List<Comment> findByParentId(Long parentId);

}