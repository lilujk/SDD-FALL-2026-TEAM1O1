package com.team1O1.api.Resource;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

/**
 * The `resources` table, plus its join tables via SQL queries:
 * `likes`, `taggings` / `warnings` / `medium` (labels, all pointing at
 * tags.id),
 * and clean-up of comments and saves when a resource is deleted.
 */
public interface ResourceRepository extends JpaRepository<Resource, Long> {
    Resource findById(long id);

    List<Resource> findByUserId(long id);

    List<Resource> findByTitle(String title);

    @Query(value = "SELECT DISTINCT x.resource_id FROM taggings x JOIN tags t ON t.id = x.tag_id WHERE t.name IN (:names)", nativeQuery = true)
    List<Number> findIdsWithTags(@Param("names") Collection<String> names);

    @Transactional
    void deleteByResourceId(Long resourceId);
    // List<Resource> findByUserIdAndTitle(long userId, String Title);

    // List<Resource> findByTags();

}