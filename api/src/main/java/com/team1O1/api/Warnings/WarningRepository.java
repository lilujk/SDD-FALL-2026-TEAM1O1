package com.team1O1.api.Warnings;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WarningRepository extends JpaRepository<Warning, Long>  {
      // Find a taggin by tag Id
    List<Warning> findByTagId(Long tagId);
    // Find all taggings with a specific resource ID
    List<Warning> findByResourceId(Long resourceId);
}