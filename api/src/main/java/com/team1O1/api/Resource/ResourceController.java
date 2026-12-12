package com.team1O1.api.Resource;

import com.team1O1.api.Tag.*;
import com.team1O1.api.Folder.FolderRepository;
import com.team1O1.api.Folder.FolderController.FolderList;
import com.team1O1.api.Folder.FolderController.FolderViewLimited;
import com.team1O1.api.History.*;

// import static org.junit.jupiter.api.DynamicTest.stream;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.team1O1.api.ResourceLikes.ResourceLike;
import com.team1O1.api.ResourceLikes.ResourceLikeRepository;
import com.team1O1.api.SavedResource.SavedResource;
import com.team1O1.api.SavedResource.SavedResourcedRepository;
import com.team1O1.api.Taggings.Tagging;
import com.team1O1.api.Taggings.TaggingsRepository;
import com.team1O1.api.User.User;
import com.team1O1.api.User.UserRepository;

import jakarta.transaction.Transactional;

/*
Routes:

GET     /resource
GET     /resource/{id}      returns resource with {id}
POST    /resource           creates and saves resource
POST    /resource
PATCH   /resource
DELETE  /resource
*/

/**
 * REST controller for resources, including tags, warnings, likes, saves, view
 * history and search.
 * All routes are under {@code /resource}.
 */
@RestController
@RequestMapping("/resource")
public class ResourceController {
    // ========================= Repositories ===================================
    // These are tables in the database that will be called in this class
	// Design pattern - Dependency Injection: Spring Boot automatically generates
	// 	and injects each repository object via the @Autowired annotation
    @Autowired
    private ResourceRepository resourceRepository;
    @Autowired
    private TagRepository tagRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private HistoryRepository historyRepository;

    /**
     * Converts a resource into the view sent to the frontend, including its tag IDs
     * and warning codes.
     *
     * @param r the resource to convert
     * @return the resource's view
     */
    private ResourceView toView(Resource r) {
        List<Tagging> taggings = taggingsRepository.findByResourceId(r.getId());
        Long[] tagStrings = new Long[taggings.size()];
        int i = 0;
        for (Tagging t : taggings) {
            tagStrings[i++] = t.getTagId();
        }

        return new ResourceView(r.getId(), r.getTitle(), r.getUserId(), tagStrings,
                warningCodes(r.getWarning()), r.getAccess(), r.getMedium(), r.getDescription(),
                r.getLink(), null /* thumbnail */, r.getApproved().booleanValue(),
                r.getValidateLink(), r.getCreated());
    }

	// Design pattern - Dependency Injection: Spring Boot automatically generates
	// 	and injects each repository object via the @Autowired annotation
    @Autowired
    private TaggingsRepository taggingsRepository;
    @Autowired
    private ResourceLikeRepository resourceLikeRepository;
    @Autowired
    private SavedResourcedRepository savedRepository;
    @Autowired
    private FolderRepository folderRepository;

    // ========================= Records ====================================
    // This defines the json that is returned to the front end
    /**
     * Request body for PATCH /resource/{id}. A null field leaves that value
     * unchanged.
     *
     * @param title       the new title
     * @param description the new description
     * @param link        the new link
     * @param free        the new access level (overridden by {@code access} if both
     *                    are given)
     * @param access      the new access level
     * @param medium      the new medium code, 0 to 11
     * @param warnings    the new warning codes, 0 to 3; an empty list clears all
     *                    warnings
     * @param tags        the new tag names, replacing all current tags; an empty
     *                    list removes all tags
     */
    public record ResourcePatch(String title, String description, String link,
            Integer free, Integer access,
            Integer medium, List<Integer> warnings, List<String> tags) {
    }

    /**
     * Response body for a single resource.
     *
     * @param id           the resource's ID (serialized as "Id")
     * @param title        the resource's title
     * @param userId       the ID of the user who posted the resource
     * @param tags         the IDs of the resource's tags
     * @param warnings     the resource's warning codes, 0 to 3
     * @param free         the resource's access level
     * @param medium       the resource's medium code, 0 to 11
     * @param description  the resource's description
     * @param link         the resource's link
     * @param thumbnail    the resource's thumbnail (currently always null)
     * @param approved     whether the resource has been approved
     * @param validateLink whether the resource's link has been manually validated
     * @param created      when the resource was created
     */
    public record ResourceView(
            @JsonProperty("Id") Long id,
            @JsonProperty("title") String title,
            @JsonProperty("userId") Long userId,
            @JsonProperty("tags") Long[] tags,
            @JsonProperty("warnings") List<Integer> warnings,
            @JsonProperty("free") Integer free,
            @JsonProperty("medium") Integer medium,
            @JsonProperty("description") String description,
            @JsonProperty("link") String link,
            @JsonProperty("thumbnail") String thumbnail,
            @JsonProperty("approved") boolean approved,
            @JsonProperty("validateLink") boolean validateLink,
            @JsonProperty("created") LocalDateTime created) {
    }

    /**
     * Response body that wraps a list of resource IDs.
     *
     * @param resourceId the resource IDs
     */
    public record ResourceList(
            @JsonProperty("resourceId") List<Long> resourceId) {
    }

    /**
     * Response body for the validate-link routes.
     *
     * @param validateLink whether the resource's link has been manually validated
     */
    public record ValidateLinkBody(Boolean validateLink) {
    }

    /**
     * Request body for POST /resource.
     *
     * @param title       the resource's title (required)
     * @param userId      the ID of the user posting the resource (required)
     * @param description the resource's description; defaults to empty
     * @param link        the resource's link (required); "https://" is added if no
     *                    scheme is given
     * @param approved    whether the resource is approved; defaults to false
     * @param access      the resource's access level; defaults to 0
     * @param medium      the resource's medium code, 0 to 11 (required)
     * @param warnings    the resource's warning codes, 0 to 3
     * @param tags        the names of the resource's tags; new tags are created as
     *                    needed
     */
    public record ResourcePost(
            String title,
            Long userId,
            String description,
            String link,
            Boolean approved,
            Integer access,
            Integer medium,
            List<Integer> warnings,
            List<String> tags) {
    }

    // ========================= Routes ========================================

    // array of ids
    // ResourceList
    /**
     * Returns a list of all resource IDs.
     * 
     * @return list of resource ids
     * 
     */
    @GetMapping(path = "/ids")
    public List<Long> getAllResourceIds() {
        return resourceRepository.findAll().stream()
                .map(Resource::getId)
                .toList();
    }

    // GET /resource/{resourceId}/validate-link -> 200 { "validateLink": false } |
    // 404
    /**
     * Checks whether or not this resource link has been manually validated by user.
     * <p>On success, sends status 200 (OK) and a {@link ValidateLinkBody} containing the validation value to the client.</p>
     * <p>If the resource does not exist, sends status 404 (Not Found) to the client.</p>
     * 
     * @param resourceId the id of the resource
     * @return a {@link ResponseEntity} with details on whether this resource has been validated, if it exists
     * 
     */
    @GetMapping("/{resourceId}/validate-link")
    public ResponseEntity<ValidateLinkBody> getValidateLink(@PathVariable("resourceId") Long resourceId) {
        return resourceRepository.findById(resourceId)
                .map(r -> ResponseEntity.ok(new ValidateLinkBody(r.getValidateLink())))
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /resource/{resourceId}/validate-link/toggle -> 200 { "validateLink":
    // true/false } | 404 (false by default)
    /**
     * Toggles the value of whether or not this resource link has been manually validated by user.
	 * <p>On success, sends status 200 (OK) and a {@link ValidateLinkBody} containing the validation value to the client.</p>
     * <p>If the resource does not exist, sends status 404 (Not Found) to the client.</p>
     * 
     * @param resourceId the id of the resource
     * @return a {@link ResponseEntity} with details on whether this resource is now validated, if it exists
     * 
     */
    @PostMapping("/{resourceId}/validate-link/toggle")
    public ResponseEntity<ValidateLinkBody> toggleValidateLink(@PathVariable("resourceId") Long resourceId) {
        Optional<Resource> found = resourceRepository.findById(resourceId);
        if (found.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Resource r = found.get();
        r.setValidateLink(!Boolean.TRUE.equals(r.getValidateLink()));
        resourceRepository.save(r);
        return ResponseEntity.ok(new ValidateLinkBody(r.getValidateLink()));
    }

    // helper function to save views
    /**
     * Records that a user viewed a resource, or updates the view time if they've
     * viewed it before.
     * 
     * @param userId     the id of the user who viewed the resource
     * @param resourceId the id of the resource that was viewed
     * 
     */
    @PostMapping(path = "/{resourceId}/viewed/{userId}")
    public void captureView(@PathVariable Long userId, @PathVariable Long resourceId) {
        History h = historyRepository.findByUserIdAndResourceId(userId, resourceId)
                .orElseGet(() -> new History(userId, resourceId));
        h.setViewed(LocalDateTime.now());
        historyRepository.save(h);
    }

    // find by id ****OLD
    /**
     * Retrieves a resource from the database.
     * <p>On success, sends status 200 (OK) and a {@link ResponseEntity} containing the resource data.</p>
     * <p>If the resource does not exist, sends status 404 (Not Found) to the client.</p>
     * 
     * @param id the id of the resource
     * @return a {@link ResponseEntity} with details on this resource, if it exists
     * 
     */
    @GetMapping(path = "/{id}")
    public ResponseEntity<ResourceView> getResource(@PathVariable Long id) {
        Optional<Resource> r = resourceRepository.findById(id);
        if (r.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        Resource rsc = r.get();

        List<Tagging> taggings = taggingsRepository.findByResourceId(rsc.getId());
        Long[] tagStrings = new Long[taggings.size()];
        int i = 0;
        for (Tagging t : taggings) {
            tagStrings[i++] = t.getTagId();
        }

        ResourceView rv = new ResourceView(rsc.getId(), rsc.getTitle(), rsc.getUserId(), tagStrings,
                warningCodes(rsc.getWarning()), rsc.getAccess(), rsc.getMedium(), rsc.getDescription(),
                rsc.getLink(), null /* thumbnail */, rsc.getApproved().booleanValue(),
                rsc.getValidateLink(), rsc.getCreated());

        return ResponseEntity.ok(rv);
    }

    /**
     * Tags a resource with the given tag names, creating any tags that don't exist
     * yet.
     * Names are trimmed, blanks are skipped and duplicates are ignored regardless
     * of case.
     *
     * @param resourceId the ID of the resource to tag
     * @param names      the tag names, or null to do nothing
     */
    private void applyTags(Long resourceId, List<String> names) {
        if (names == null)
            return;

        Map<String, String> unique = new LinkedHashMap<>();
        for (String n : names) {
            if (n == null)
                continue;
            String s = n.trim();
            if (!s.isEmpty())
                unique.putIfAbsent(s.toLowerCase(), s);
        }

        for (String s : unique.values()) {
            Tag t = tagRepository.findByName(s).stream().findFirst()
                    .orElseGet(() -> tagRepository.save(new Tag(s, 0)));
            taggingsRepository.save(new Tagging(t.getId(), resourceId));
        }
    }

    /**
     * Checks whether a medium code is valid.
     *
     * @param m the medium code
     * @return true if the code is null or from 0 to 11
     */
    private boolean isValidMedium(Integer m) {
        return m == null || (m >= 0 && m <= 11);
    }

    /**
     * Checks whether a list of warning codes is valid.
     *
     * @param codes the warning codes
     * @return true if the list is null or every code is from 0 to 3
     */
    private boolean isValidWarnings(List<Integer> codes) {
        return codes == null || codes.stream().allMatch(c -> c != null && c >= 0 && c <= 3);
    }

    // list of codes -> stored mask (null = no warnings)
    /**
     * Converts a list of warning codes into the bitmask stored in the database.
     *
     * @param codes the warning codes, 0 to 3
     * @return the bitmask, or null if there are no warnings
     */
    private Integer toWarningMask(List<Integer> codes) {
        if (codes == null || codes.isEmpty())
            return null;
        int mask = 0;
        for (Integer c : codes)
            mask |= (1 << c);
        return mask;
    }

    // stored mask -> list of codes, e.g. 9 -> [0, 3]
    /**
     * Converts a stored warning bitmask into a list of warning codes. For example,
     * 9 becomes [0, 3].
     *
     * @param mask the stored bitmask, or null for no warnings
     * @return the warning codes, or an empty list if there are none
     */
    private List<Integer> warningCodes(Integer mask) {
        List<Integer> out = new ArrayList<>();
        if (mask == null)
            return out;
        for (int i = 0; i <= 3; i++) {
            if ((mask & (1 << i)) != 0)
                out.add(i);
        }
        return out;
    }

    /**
     * Creates and stores a new resource in the database and returns its ID.
     * <p>On success, sends status 201 (Created) and the new resource's ID to the client.</p>
     * <p>If the user provides incorrectly formatted data, sends status 400 (Bad Request) to the client.</p>
     * 
     * @param req a request body with data about the resource
     * @return a {@link ResponseEntity} with the new resource's ID, if created
     * 
     */
    // import org.springframework.transaction.annotation.Transactional;
    @Transactional
    @PostMapping(path = "", consumes = "application/json")
    public ResponseEntity<Long> postResource(@RequestBody ResourcePost req) {
        if (req == null || req.title() == null || req.title().isBlank()
                || req.userId() == null || req.link() == null || req.link().isBlank()
                || req.medium() == null || !isValidMedium(req.medium())
                || !isValidWarnings(req.warnings())) {
            return ResponseEntity.badRequest().build();
        }

        String link = req.link().trim();
        if (!link.startsWith("http://") && !link.startsWith("https://")) {
            link = "https://" + link;
        }

        Resource r = new Resource(req.title(), req.userId(),
                req.description() == null ? "" : req.description(),
                link,
                Boolean.TRUE.equals(req.approved()),
                req.access() == null ? 0 : req.access(),
                req.medium());
        r.setWarning(toWarningMask(req.warnings()));

        Resource saved = resourceRepository.save(r);
        applyTags(saved.getId(), req.tags());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved.getId());
    }
    // @PostMapping(path = "", consumes = "application/json")
    // public ResponseEntity<Long> postResource(@RequestBody Resource resource) {
    // resourceRepository.save(resource);
    // return ResponseEntity.status(HttpStatus.CREATED).body(resource.getId());
    // }

    // PATCH /resource/{id} -> 200 with the updated resource, 404 if it doesn't
    // exist
    /**
     * Updates an existing resource in the database.
     * <p>On success, sends status 200 (OK) and the modified resource data to the client.</p>
     * <p>If the user provides incorrectly formatted data, sends status 400 (Bad Request) to the client.</p>
     * <p>If the resource does not exist, sends status 404 (Not Found) to the client.</p>
     * 
     * @param id    the id of the resource to update
     * @param patch a {@link ResourcePatch} specifying the changed components
     * @return a {@link ResponseEntity} with the new resource data, if the request was successful
     * 
     */
    @Transactional
    @PatchMapping(path = "/{id}", consumes = "application/json")
    public ResponseEntity<ResourceView> updateResource(@PathVariable("id") Long id,
            @RequestBody ResourcePatch patch) {
        if (!isValidMedium(patch.medium()) || !isValidWarnings(patch.warnings())) {
            return ResponseEntity.badRequest().build();
        }
        Optional<Resource> found = resourceRepository.findById(id);
        if (found.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Resource r = found.get();

        if (patch.title() != null)
            r.setTitle(patch.title());
        if (patch.description() != null)
            r.setDescription(patch.description());
        if (patch.link() != null)
            r.setLink(patch.link());
        if (patch.free() != null)
            r.setAccess(patch.free());
        if (patch.access() != null)
            r.setAccess(patch.access());
        if (patch.medium() != null)
            r.setMedium(patch.medium());
        if (patch.warnings() != null) // null = unchanged, [] = clear all warnings
            r.setWarning(toWarningMask(patch.warnings()));

        Resource saved = resourceRepository.save(r);

        // null = leave tags alone, [] = remove all tags, otherwise replace the whole
        // set
        if (patch.tags() != null) {
            taggingsRepository.deleteByResourceId(id);
            taggingsRepository.flush();
            applyTags(id, patch.tags());
        }
        return ResponseEntity.ok(toView(saved));
    }

    /**
     * Deletes a resource from the database.
     * <p>On success, sends status 200 (OK) and the text "Resource deleted" to the client.</p>
     * <p>If the resource does not exist, sends status 404 (Not Found) to the client.</p>
     * 
     * @param id the id of the resource to delete
     * @return a {@link ResponseEntity} with information text on whether the request was successful or not
     * 
     */
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<String> deleteResource(@PathVariable Long id) {
        if (!resourceRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Resource not found");
        }

        resourceRepository.deleteById(id);
        return ResponseEntity.status(HttpStatus.OK).body("Resource deleted");
    }

    // findByuserId ->
    /**
     * Gets all resources authored by a user with a given user ID and returns a list of their IDs
     * 
     * @param userId the userId of the author of the resources to find
     * @return a list of resource IDs
     * 
     */
    @GetMapping("/user/{userId}")
    public List<Long> findResourceByUser(@PathVariable("userId") Long userId) {
        return resourceRepository.findByUserId(userId).stream()
                .map(Resource::getId)
                .toList();
    }

    /**
     * Gets all resources authored by a user with a specific username and returns a list of their IDs
     * 
     * @param name the name of the author of the resources to find
     * @return a list of resource IDs
     * 
     */
    @GetMapping("/author/{name}")
    public List<Long> findResourceByAuthor(@PathVariable("name") String name) {
        List<User> l = userRepository.findByUsername(name);
        if (l.size() == 0) {
            return List.of();
        }
        return resourceRepository.findByUserId(l.getFirst().getId()).stream()
                .map(Resource::getId)
                .toList();
    }

    // GET /resource/tags/{tagName} -> [1, 4, 9] : IDs of every resource with that
    // tag ([] if none)
    /**
     * Gets all resources tagged with a given tag and returns a list of their IDs
     * 
     * @param tagName the name of the tag
     * @return a list of resource IDs
     * 
     */
    @GetMapping("/tags/{tagName}")
    public List<Long> findResourceByTag(@PathVariable("tagName") String tagName) {
        return resourceRepository.findIdsWithTags(List.of(tagName)).stream()
                .map(Number::longValue)
                .toList();
    }

    /**
     * Gets all resources that meet a given set of {@link Search} criteria and returns a list of
	 * their IDs
     * 
     * @param search the Search criteria to use
     * @return a list of resource IDs
     * 
     */
    @PostMapping("/search")
    public List<Long> searchResources(@RequestBody Search search) {
        List<Long> fin = new ArrayList<Long>();
        // List<Long> title = new ArrayList<Long>();
        List<Long> author = new ArrayList<Long>();
        List<Long> tags = new ArrayList<Long>();
        // search by title
        if (search.getTitle() != "") {
            fin = resourceRepository.findByTitle(search.getTitle()).stream().map(Resource::getId).toList();
        }
        // search by author
        if (search.getAuthor() != "") {
            author = findResourceByAuthor(search.getAuthor());
            if (search.getTitle() != "") {
                fin = author.stream().distinct().filter(fin::contains).toList();
            } else {
                fin = author;
            }
        }
        // search by tags
        if (search.getTag() != "") {
            List<String> tagList = Arrays.asList(search.getTag().split(",", -1));
            for (String t : tagList) {
                List<Tag> tag = tagRepository.findByName(t);
                if (tag.isEmpty()) {
                    continue;
                }
                Long tid = tag.getFirst().getId();
                tags = taggingsRepository.findByTagId(tid).stream().map(Tagging::getResourceId).toList();
            }
            if (search.getTitle() != "" || search.getAuthor() != "") {
                fin = tags.stream().distinct().filter(fin::contains).toList();
            } else {
                fin = tags;
            }
        }
        if (search.getAuthor() == "" && search.getTitle() == "" && search.getTag() == "") {
            fin = getAllResourceIds();
        }

        return fin;
    }

    // POST /resource/{id}/like body: { "userId": 1 } -> 200 with the new like
    // count, 404 if no such resource
    /**
     * Toggles the like corresponding to this user and returns the new count of likes for this resource
     * <p>On success, sends status 200 (OK) and the new like count to the client.</p>
     * <p>If the resource does not exist, sends status 404 (Not Found) to the client.</p>
     * 
     * @param id     the ID of the resource that the user is liking
     * @param userId the user ID of the user that is liking the resource
     * @return a {@link ResponseEntity} with the new like count on the resource, if the resource exists
     * 
     */
    @PostMapping("/{id}/like/{userId}")
    public ResponseEntity<Long> likeResource(@PathVariable("id") Long id, @PathVariable Long userId) {
        if (!resourceRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        if (!resourceLikeRepository.existsByResourceIdAndUserId(id, userId)) { // no double-likes
            resourceLikeRepository.save(new ResourceLike(userId, id));
        } else {
            resourceLikeRepository.deleteByResourceIdAndUserId(id, userId);
        }
        return ResponseEntity.ok(resourceLikeRepository.countByResourceId(id));
    }

    // like count
    /**
     * Checks whether a given user has liked a given post.
     * <p>Sends status 200 (OK) and a boolean to the client.</p>
     * 
     * @param id     the resource ID
     * @param userId the user ID
     * @return a {@link ResponseEntity} with a boolean based on whether the user has liked the post
     */
    @GetMapping("/{id}/like/{userId}")
    public ResponseEntity<Boolean> getLike(@PathVariable("id") Long id, @PathVariable("userId") Long userId) {
        return ResponseEntity.ok(resourceLikeRepository.existsByResourceIdAndUserId(id, userId));
    }

    /**
     * Retrieves the number of likes on a given post.
     * <p>Sends status 200 (OK) and the number of likes to the client.</p>
     * 
     * @param id the id of the resource
     * @return a {@link ResponseEntity} with the number of likes on the post
     * 
     */
    @GetMapping("/{id}/like")
    public ResponseEntity<Long> getLikeCount(@PathVariable("id") Long id) {
        return ResponseEntity.ok(resourceLikeRepository.countByResourceId(id));
    }

    // POST /resource/{resourceId}/save/{userId}/{folderId}
    /**
     * Saves a resource to one of a user's folders, or removes it if it's already
     * saved there.
     * <p>Sends status 200 (OK) to the client.</p>
     * 
     * @param resourceId the ID of the resource
     * @param userId   the ID of the user
     * @param folderId the ID of the folder
     * @return a {@link ResponseEntity}
     * 
     */
    @PostMapping("/{resourceId}/save/{userId}/{folderId}")
    public ResponseEntity<String> saveResource(@PathVariable Long resourceId,
            @PathVariable Long userId, @PathVariable Long folderId) {
        // add if exists by rid and uid then duplicate error
        if (!savedRepository.existsByUserIdAndResourceIdAndFolderId(userId, resourceId, folderId)) { // no double-likes
            savedRepository.save(new SavedResource(userId, resourceId, folderId));
            return ResponseEntity.status(HttpStatus.OK).build();
        } else {
            savedRepository.deleteByResourceIdAndUserIdAndFolderId(resourceId, userId, folderId);
        }
        // savedRepository.save(resource);
        return ResponseEntity.status(HttpStatus.OK).build();

    }

    // GET /resource/{resourceId}/save/{userId}
    /**
     * Gets the folders a user has saved a given resource to.
     * <p>If the user has saved the resource, sends status 200 (OK) and a list of folders by the user containing the resource to the client.</p>
     * <p>If the user has not saved the resource, sends status 200 (OK) to the client with no other data.</p>
     *
     * @param resourceId the ID of the resource
     * @param userId     the ID of the user
     * @return a {@link ResponseEntity} with a list of folders, if the user has saved the resource; otherwise, an empty entity
     */
    @GetMapping("/{resourceId}/save/{userId}")
    public ResponseEntity<FolderList> isSaved(@PathVariable Long resourceId,
            @PathVariable Long userId) {
        if (savedRepository.existsByUserIdAndResourceId(userId, resourceId)) {
            List<FolderViewLimited> fl = new ArrayList<>();
            List<SavedResource> s = savedRepository.findByUserIdAndResourceId(userId, resourceId);
            for (SavedResource resource : s) {
                fl.add(new FolderViewLimited(userId,
                        folderRepository.findByNumberAndUserId(resource.getNumber(), userId).getTitle(),
                        resource.getNumber()));
            }
            return ResponseEntity.status(HttpStatus.OK).body(new FolderList(fl));
        } else {
            return ResponseEntity.status(HttpStatus.OK).build();
        }
    }

}