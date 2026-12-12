package com.team1O1.api.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.springframework.web.bind.annotation.DeleteMapping;

import com.team1O1.api.Folder.Folder;
import com.team1O1.api.Folder.FolderRepository;
import com.team1O1.api.History.HistoryRepository;

/**
 * REST controller for user accounts and their viewing history.
 * All routes are under {@code /user}.
 */
@RestController
@RequestMapping("/user")
public class UserController {

    // ================ Repositories ===================
	// Design pattern - Dependency Injection: Spring Boot automatically generates
	// 	and injects each repository object via the @Autowired annotation
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private HistoryRepository historyRepository;
    @Autowired
    private FolderRepository folderRepository;

    /**
     * Request body for a PATCH request affecting a user
     * 
     * @param username the user's new username
     * @param email the user's new email address
     * @param password the user's new password
     * @param bio the user's new biography
     */
    public record UserPatch(String username, String email, String password, String bio) {
    }

    // ========= helper records and functions ==============
    /**
     * Response body for a single user.
     *
     * @param id       the user's ID (serialized as "Id")
     * @param username the user's username
     * @param email    the user's email address
     * @param password the user's password
     * @param bio      the user's bio
     * @param created  when the user's account was created
     */
    public record UserView(
            @JsonProperty("Id") Long id,
            @JsonProperty("username") String username,
            @JsonProperty("email") String email,
            @JsonProperty("password") String password,
            @JsonProperty("bio") String bio,
            LocalDateTime created) {
    }

    /**
     * One entry in a user's viewing history.
     * 
     * @param resourceId the ID of the viewed resource
     * @param viewed the time that the resource was viewed
     */
    public record HistoryItem(
            @JsonProperty("resourceId") Long resourceId,
            @JsonProperty("viewed") LocalDateTime viewed) {
    }

    /**
     * Request body for adding a resource to a user's history. Currently unused:
     * views are recorded by
     * POST /resource/{resourceId}/viewed/{userId}.
     *
     * @param resourceId the ID of the resource that was viewed
     */
    public record HistoryRequest(Long resourceId) {
    }

    /**
     * Converts a user into the view sent to the frontend.
     *
     * @param r the user to convert
     * @return the user's view
     */
    private UserView toView(User r) {
        return new UserView(r.getId(), r.getUsername(), r.getEmail(), r.getPassword(), r.getBio(), r.getCreated());
    }

    // =============== routes ====================

    // ---------------- account basics + editing -----------------
    // POST /user
    /**
     * Creates a user and gives them a default "Saved Resources" folder.
     * POST /user
     *
     * @param user the user to create
     * @return 201 Created with the body "ok"
     */
    @PostMapping(path = "", consumes = "application/json")
    public ResponseEntity<String> postUser(@RequestBody User user) {
        userRepository.save(user);
        folderRepository.save(new Folder("Saved Resources", user.getId(), "General saved resources", 0l));
        return ResponseEntity.status(HttpStatus.CREATED).body("ok");
    }

    // GET /user/{userId}
    /**
     * Gets a user's account details.
     * GET /user/{userId}
     *
     * @param userId the ID of the user
     * @return 200 OK with the user, or 404 with a placeholder user whose ID is -1
     *         if they don't exist
     */
    @GetMapping(path = "/{userId}")
    public ResponseEntity<UserView> getUser(@PathVariable Long userId) {
        Optional<User> u = userRepository.findById(userId);
        if (u.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new UserView(-1l, "", "", "", "", LocalDateTime.now()));
        }
        UserView user = new UserView(u.get().getId(), u.get().getUsername(), u.get().getEmail(), u.get().getPassword(),
                u.get().getBio(), LocalDateTime.now());
        return ResponseEntity.ok(user);
    }

    // PATCH/{userid}->200
    // with the
    // updated User,404 if it doesn'texist
    /**
     * Updates the fields of a user's account that are included in the request.
     * PATCH /user/{userId}
     *
     * @param id    the ID of the user to update
     * @param patch the fields to change
     * @return 200 OK with the updated user, or 404 if they don't exist
     */
    @PatchMapping(path = "/{userId}", consumes = "application/json")
    public ResponseEntity<UserView> updateUser(@PathVariable("userId") Long id,
            @RequestBody UserPatch patch) {
        Optional<User> found = userRepository.findById(id);
        if (found.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        User u = found.get();

        if (patch.username() != null)
            u.setUsername(patch.username());
        if (patch.email() != null)
            u.setEmail(patch.email());
        if (patch.password() != null)
            u.setPassword(patch.password());
        if (patch.bio() != null)
            u.setBio(patch.bio());

        User saved = userRepository.save(u);
        return ResponseEntity.ok(toView(saved));
    }

    // ----------------------- viewing history --------------------------

    // GET /user/{userId}/history -> [{ "resourceId": 5, "viewed":
    // "2026-11-13T09:40:00" }, ...] newest first, max 20
    /**
     * Gets the resources a user viewed most recently, newest first, up to 20.
     * GET /user/{userId}/history
     *
     * @param userId the ID of the user
     * @return the user's most recent history entries
     */
    @GetMapping(path = "/{userId}/history")
    public List<HistoryItem> getHistory(@PathVariable("userId") Long userId) {
        return historyRepository.findTop20ByUserIdOrderByViewedDesc(userId).stream()
                .map(h -> new HistoryItem(h.getResourceId(), h.getViewed()))
                .toList();
    }

    // DELETE /user/{userId}/history -> clears the user's history
    /**
     * Clears a user's viewing history.
     * DELETE /user/{userId}/history
     *
     * @param userId the ID of the user
     * @return 204 No Content
     */
    @DeleteMapping(path = "/{userId}/history")
    public ResponseEntity<Void> clearHistory(@PathVariable("userId") Long userId) {
        historyRepository.deleteByUserId(userId);
        return ResponseEntity.noContent().build();
    }

}
