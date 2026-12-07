package com.team1O1.api.Folder;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FolderRepository extends JpaRepository<Folder, Integer> {
	Folder findById(long id);
	Folder findByNumberAndUserId(long id, long userId);
	List<Folder> findByUserId(Long userId);
	Long countByUserId(long id);
}
