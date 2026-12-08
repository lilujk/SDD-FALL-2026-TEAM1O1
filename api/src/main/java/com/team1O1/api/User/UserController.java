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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.team1O1.api.SavedResource.SavedResource;
import com.team1O1.api.SavedResource.SavedResourcedRepository;
import com.team1O1.api.Taggings.Tagging;

import org.springframework.web.bind.annotation.DeleteMapping;

import com.team1O1.api.Folder.Folder;
import com.team1O1.api.Folder.FolderRepository;
import com.team1O1.api.History.History;
import com.team1O1.api.History.HistoryRepository;
import com.team1O1.api.Resource.ResourceController.ResourcePatch;
import com.team1O1.api.Resource.ResourceController.ResourceView;

@RestController
@RequestMapping("/user")
public class UserController {

//================ Repositories ===================
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private HistoryRepository historyRepository;
    @Autowired
    private FolderRepository folderRepository;
    public record UserPatch(String username, String email, String password, String bio) {
    }

//========= helper records and functions ==============
    /**
     * User. image is always null for now. created: seconds since the Unix epoch.
     * Passwords are never returned.
     */
    public record UserView(
            @JsonProperty("Id") Long id,
            @JsonProperty("username") String username,
            @JsonProperty("email") String email,
            @JsonProperty("password") String password,
            @JsonProperty("bio") String bio,
            LocalDateTime created) {
    }

    /** One entry in a user's viewing history. */
    public record HistoryItem(
            @JsonProperty("resourceId") Long resourceId,
            @JsonProperty("viewed") LocalDateTime viewed) {
    }

    /** Body of POST /user/{userId}/history. */
    public record HistoryRequest(Long resourceId) {
    }

    private UserView toView(User r) {
        return new UserView(r.getId(), r.getUsername(), r.getEmail(), r.getPassword(), r.getBio(), r.getCreated());
    }

 //=============== routes ====================   
    
    // ---------------- account basics + editing -----------------
    //POST /user
    @PostMapping(path = "", consumes = "application/json")
    public ResponseEntity<String> postUser(@RequestBody User user) {
        userRepository.save(user);
        folderRepository.save(new Folder("Saved Resources",user.getId(),"General saved resources",0l));
        return ResponseEntity.status(HttpStatus.CREATED).body("ok");
    }

    //GET /user/{userId}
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
    @GetMapping(path = "/{userId}/history")
    public List<HistoryItem> getHistory(@PathVariable("userId") Long userId) {
        return historyRepository.findTop20ByUserIdOrderByViewedDesc(userId).stream()
                .map(h -> new HistoryItem(h.getResourceId(), h.getViewed()))
                .toList();
    }

    // DELETE /user/{userId}/history -> clears the user's history
    @DeleteMapping(path = "/{userId}/history")
    public ResponseEntity<Void> clearHistory(@PathVariable("userId") Long userId) {
        historyRepository.deleteByUserId(userId);
        return ResponseEntity.noContent().build();
    }


}
