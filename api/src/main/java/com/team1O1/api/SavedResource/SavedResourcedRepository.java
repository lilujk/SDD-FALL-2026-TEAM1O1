package com.team1O1.api.SavedResource;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

@Repository
public interface SavedResourcedRepository extends JpaRepository<SavedResource, Long>  {
      // Find a taggin by tag Id
    List<SavedResource> findByUserIdAndFolderId(Long userId, Long folderId);

    boolean existsByUserIdAndResourceId(Long userId, Long resourceId);
    List<SavedResource> findByUserIdAndResourceId(Long userId, Long resourceId);
    boolean existsByUserIdAndResourceIdAndFolderId(Long userId, Long resourceId,Long folderId);



    @Transactional
  void deleteByResourceIdAndUserIdAndFolderId(Long resourceId, Long userId, Long folderId);
    // Find all taggings with a specific resource ID
}