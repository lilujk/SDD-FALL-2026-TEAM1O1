package com.team1O1.api.Folder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.team1O1.api.SavedResource.SavedResource;
import com.team1O1.api.SavedResource.SavedResourcedRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
/*
Routes:
POST     /user/{uid}/folder



*/

/**
 * REST controller for a user's folders of saved resources.
 * All routes are under {@code /user/{userId}/folder}.
 */
@RestController
@RequestMapping("/user")
public class FolderController {
    // ===================== Repositories =====================
	// Design pattern - Dependency Injection: Spring Boot automatically generates
	// 	and injects each repository object via the @Autowired annotation
    @Autowired
    private FolderRepository folderRepository;
    @Autowired
    private SavedResourcedRepository savedRepository;

    // ================== Helper Records and Functions ============================

    /**
     * Response body for a single folder and its contents (IDs
     * of the saved resources, created: seconds since the Unix
     * epoch)
     *
     * @param id       the folder's database ID (serialized as "Id")
     * @param title    the folder's title
     * @param contents the IDs of the resources saved in the folder
     * @param created  when the folder was created
     */
    public record FolderView(
            @JsonProperty("Id") Long id,
            String title,
            List<Long> contents,
            LocalDateTime created) {
    }

    /**
     * Short summary of a folder, used in folder lists.
     *
     * @param id           the ID of the user who owns the folder (serialized as
     *                     "userId")
     * @param title        the folder's title
     * @param folderNumber the folder's number among the user's folders
     */
    public record FolderViewLimited(
            @JsonProperty("userId") Long id,
            String title,
            Long folderNumber) {
    }

    /**
     * Response body that wraps a user's folders.
     *
     * @param folders summaries of the user's folders
     */
    public record FolderList(
            List<FolderViewLimited> folders) {
    }

    // =========================== Routes ==============================
    // POST /user/{userId}/folder
    /**
     * Creates a folder for a user and numbers it after the user's existing folders.
     * POST /user/{userId}/folder
     *
     * @param userId the ID of the user who owns the folder
     * @param folder the folder to save
     */
    @PostMapping(path = "/{userId}/folder", consumes = "application/json")
    public void postFolder(@PathVariable int userId, @RequestBody Folder folder) {
        Long i = folderRepository.countByUserId(userId);
        folder.setNumber(i);
        folderRepository.save(folder);
    }

    // Get /user/{userId}/folder
    /**
     * Gets summaries of all of a user's folders.
     * GET /user/{userId}/folder
     *
     * @param userId the ID of the user
     * @return 200 OK with the user's folders
     */
    @GetMapping("/{userId}/folder")
    public ResponseEntity<FolderList> getFolderList(@PathVariable Long userId) {
        List<Folder> f = folderRepository.findByUserId(userId);
        List<FolderViewLimited> fl = new ArrayList<>();
        for (Folder folder : f) {
            fl.add(new FolderViewLimited(userId, folder.getTitle(), folder.getNumber()));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new FolderList(fl));
    }

    // Get /user/{userId}/folder/{folderId}
    /**
     * Gets one of a user's folders and the IDs of the resources saved in it.
     * GET /user/{userId}/folder/{folderId}
     *
     * @param userId   the ID of the user
     * @param folderId the folder's number among the user's folders (not its
     *                 database ID)
     * @return 200 OK with the folder
     */
    @GetMapping(path = "/{userId}/folder/{folderId}")
    public ResponseEntity<FolderView> getFolder(@PathVariable Long userId, @PathVariable Long folderId) {
        Folder f = folderRepository.findByNumberAndUserId(folderId, userId);
        List<Long> saved = savedRepository.findByUserIdAndFolderId(userId, folderId).stream()
                .map(SavedResource::getResourceId).toList();
        FolderView fv = new FolderView(f.getId(), f.getTitle(), saved, f.getCreated());
        return ResponseEntity.status(HttpStatus.OK).body(fv);

    }

}