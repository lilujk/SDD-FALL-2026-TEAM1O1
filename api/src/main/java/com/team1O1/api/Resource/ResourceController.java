package com.team1O1.api.Resource;

import com.team1O1.api.Tag.*;
import com.team1O1.api.Folder.FolderRepository;
import com.team1O1.api.Folder.Folder;
import com.team1O1.api.Folder.FolderController.FolderList;
import com.team1O1.api.Folder.FolderController.FolderViewLimited;
import com.team1O1.api.History.*;

// import static org.junit.jupiter.api.DynamicTest.stream;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
import org.springframework.web.bind.annotation.RequestParam;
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
import com.team1O1.api.User.UserController.UserView;

/*
Routes:

GET     /resource
GET     /resource/{id}      returns resource with {id}
POST    /resource           creates and saves resource
POST    /resource
PATCH   /resource
DELETE  /resource
*/

@RestController
@RequestMapping("/resource")
public class ResourceController {
    // ========================= Repositories ===================================
    // These are tables in the database that will be called in this class
    @Autowired
    private ResourceRepository resourceRepository;
    @Autowired
    private TagRepository tagRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private HistoryRepository historyRepository;

    private ResourceView toView(Resource r) {
        List<Tagging> taggings = taggingsRepository.findByResourceId(r.getId());
        Long[] tagStrings = new Long[taggings.size()];
        int i = 0;
        for (Tagging t : taggings) {
            tagStrings[i++] = t.getTagId();
        }

        return new ResourceView(r.getId(), r.getTitle(), r.getUserId(), tagStrings,
                null /* warnings */, r.getAccess(), null /* mediums */, r.getDescription(),
                r.getLink(), null /* thumbnail */, r.getApproved().booleanValue(), r.getValidateLink(), r.getCreated());
    }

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
    public record ResourcePatch(String title, String description, String link, Integer free) {
    }

    public record ResourceView(
            @JsonProperty("Id") Long id,
            @JsonProperty("title") String title,
            @JsonProperty("userId") Long userId,
            @JsonProperty("tags") Long[] tags,
            @JsonProperty("warnings") String[] warnings,
            @JsonProperty("free") Integer free,
            @JsonProperty("mediums") String[] mediums,
            @JsonProperty("description") String description,
            @JsonProperty("link") String link,
            @JsonProperty("thumbnail") String thumbnail,
            @JsonProperty("approved") boolean approved,
            @JsonProperty("validateLink") boolean validateLink,
            @JsonProperty("created") LocalDateTime created) {
    }

    public record ResourceList(
            @JsonProperty("resourceId") List<Long> resourceId) {
    }

    /** Body of POST /resource/{id}/like. Temporary until login is wired up. */
    public record LikeRequest(Long userId) {
    }

    public record ValidateLinkBody(Boolean validateLink) {
    }

    // --- Helper Function to turn Resource to ResourceView ---
    // private ResourceView toView(Resource r) {
    // return new ResourceView(r.getId(), r.getTitle(), r.getUserId(),
    // r.getDescription(),
    // r.getLink(), Boolean.TRUE.equals(r.getApproved()), r.getAccess(),
    // r.getCreated());
    // }
    // ========================= Routes ========================================

    // array of ids
    // ? is this suppoused to return a list of longs or is it suppoused to be
    // ResourceList
    // ? also why /ids and not just empty so its GET /resource
    @GetMapping(path = "/ids")
    public List<Long> getAllResourceIds() {
        return resourceRepository.findAll().stream()
                .map(Resource::getId)
                .toList();
    }

    // GET /resource/{resourceId}/validate-link -> 200 { "validateLink": false } |
    // 404
    @GetMapping("/{resourceId}/validate-link")
    public ResponseEntity<ValidateLinkBody> getValidateLink(@PathVariable("resourceId") Long resourceId) {
        return resourceRepository.findById(resourceId)
                .map(r -> ResponseEntity.ok(new ValidateLinkBody(r.getValidateLink())))
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /resource/{resourceId}/validate-link/toggle -> 200 { "validateLink":
    // true/false } | 404 (false by default)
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
    @PostMapping(path = "/{resourceId}/viewed/{userId}")
    public void captureView(@PathVariable Long userId,@PathVariable Long resourceId) {
        History h = historyRepository.findByUserIdAndResourceId(userId, resourceId)
                .orElseGet(() -> new History(userId, resourceId));
        h.setViewed(LocalDateTime.now());
        historyRepository.save(h);
    }

    // find by id ****OLD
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
                null /* warnings */, rsc.getAccess(), null /* mediums */, rsc.getDescription(),
                rsc.getLink(), null /* thumbnail */, rsc.getApproved().booleanValue(), rsc.getValidateLink(),
                rsc.getCreated());

        return ResponseEntity.status(HttpStatus.CREATED).body(rv);
    }

    // @GetMapping("/{id}")
    // public ResponseEntity<ResourceView> getResource(@PathVariable("id") Long id,
    // @RequestParam(name = "userId", required = false) Long userId) {
    // Optional<Resource> found = resourceRepository.findById(id);
    // if (found.isEmpty()) {
    // return ResponseEntity.notFound().build();
    // }
    // if (userId != null) {
    // recordView(userId, id);
    // }
    // return ResponseEntity.ok(toView(found.get()));
    // }

    @PostMapping(path = "", consumes = "application/json")
    public ResponseEntity<Long> postResource(@RequestBody Resource resource) {
        resourceRepository.save(resource);
        return ResponseEntity.status(HttpStatus.CREATED).body(resource.getId());
    }

    // PATCH /resource/{id} -> 200 with the updated resource, 404 if it doesn't
    // exist
    @PatchMapping(path = "/{id}", consumes = "application/json")
    public ResponseEntity<ResourceView> updateResource(@PathVariable("id") Long id,
            @RequestBody ResourcePatch patch) {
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

        Resource saved = resourceRepository.save(r);
        return ResponseEntity.ok(toView(saved));
    }
    // @PatchMapping(path = "/{id}", consumes = "application/json")
    // public String updateResource(@PathVariable long id, @RequestBody Resource
    // resource) {
    // return "TODO: update resource";
    // }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<String> deleteResource(@PathVariable Long id) {
        if (!resourceRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Resource not found");
        }

        resourceRepository.deleteById(id);
        return ResponseEntity.status(HttpStatus.OK).body("Resource deleted");
    }

    // findByuserId ->
    @GetMapping("/user/{userId}")
    public List<Long> findResourceByUser(@PathVariable("userId") Long userId) {
        return resourceRepository.findByUserId(userId).stream()
                .map(Resource::getId)
                .toList();
    }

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

    @GetMapping("/price/{price}")
    public ResponseEntity<String> filterByPrice(int price) {
        return ResponseEntity.status(HttpStatus.OK).body("");
    }

    // GET /resource/tags/{tagName} -> [1, 4, 9] : IDs of every resource with that
    // tag ([] if none)
    @GetMapping("/tags/{tagName}")
    public List<Long> findResourceByTag(@PathVariable("tagName") String tagName) {
        return resourceRepository.findIdsWithTags(List.of(tagName)).stream()
                .map(Number::longValue)
                .toList();
    }


    @PostMapping("/search")
    public List<Long> searchResources(@RequestBody Search search){
        List<Long> fin= new ArrayList<Long>();
        // List<Long> title = new ArrayList<Long>();
        List<Long> author = new ArrayList<Long>();
        List<Long> tags = new ArrayList<Long>();
        //search by title
        if (search.getTitle()!=""){
            fin = resourceRepository.findByTitle(search.getTitle()).stream().map(Resource::getId).toList();
        }
        //search by author
        if (search.getAuthor()!=""){
            author = findResourceByAuthor(search.getAuthor());
            if (search.getTitle()!=""){
                fin = author.stream().distinct().filter(fin::contains).toList();
            }
            else{
                fin = author;
            }
        }
        //search by tags
        if (search.getTag()!=""){
            List<String> tagList = Arrays.asList(search.getTag().split(",", -1));
            for (String t : tagList) {
                List<Tag> tag = tagRepository.findByName(t);
                if (tag.isEmpty()){
                    continue;
                }
                Long tid = tag.getFirst().getId();
                tags = taggingsRepository.findByTagId(tid).stream().map(Tagging::getResourceId).toList();
            }
            if (search.getTitle()!=""||search.getAuthor()!=""){
                fin = tags.stream().distinct().filter(fin::contains).toList();
            }
            else{
                fin = tags;
            }
        }
        if (search.getAuthor()==""&&search.getTitle()==""&&search.getTag()==""){
            fin =  getAllResourceIds();
        }

        return fin;
    }

    /**
     * .stream().distinct().filter(fin::contains).toList()
     * Adds the resource to the user's history, or moves it to the top if it's
     * already there.
     */

    // POST /resource/{id}/like body: { "userId": 1 } -> 200 with the new like
    // count, 404 if no such resource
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
    @GetMapping("/{id}/like/{userId}")
    public ResponseEntity<Boolean> getLike(@PathVariable("id") Long id, @PathVariable("userId") Long userId) {
        return ResponseEntity.ok(resourceLikeRepository.existsByResourceIdAndUserId(id,userId));
    }

    @GetMapping("/{id}/like")
    public ResponseEntity<Long> getLikeCount(@PathVariable("id") Long id) {
        return ResponseEntity.ok(resourceLikeRepository.countByResourceId(id));
    }

    // }

    @PostMapping("/{resourceId}/save/{userId}/{folderId}")
    public ResponseEntity<String> saveResource(@PathVariable Long resourceId,
            @PathVariable Long userId, @PathVariable Long folderId) {
        // add if exists by rid and uid then duplicate error
        if (!savedRepository.existsByUserIdAndResourceIdAndFolderId(userId,resourceId,folderId)) { // no double-likes
           savedRepository.save(new SavedResource(userId,resourceId,folderId));
            return ResponseEntity.status(HttpStatus.OK).build();
        } else {
            savedRepository.deleteByResourceIdAndUserIdAndFolderId(resourceId, userId, folderId);
        }
        // savedRepository.save(resource);
        return ResponseEntity.status(HttpStatus.OK).build();

    }

    @GetMapping ("/{resourceId}/save/{userId}")
    public ResponseEntity<FolderList> isSaved (@PathVariable Long resourceId,
            @PathVariable Long userId){
        if (savedRepository.existsByUserIdAndResourceId(userId,resourceId)) { // no double-likes
            List<FolderViewLimited> fl = new ArrayList<>();
            List<SavedResource> s = savedRepository.findByUserIdAndResourceId(userId, resourceId);
            for (SavedResource resource : s) {
                fl.add(new FolderViewLimited(userId, folderRepository.findByNumberAndUserId(resource.getNumber(),userId).getTitle()
                , resource.getNumber()));
            }
            return ResponseEntity.status(HttpStatus.OK).body(new FolderList(fl));
        } else {
            return ResponseEntity.status(HttpStatus.OK).build();
        }
    }

}
/*
        List<FolderViewLimited> fl = new ArrayList<>();
        for (Folder folder : f) {
            fl.add(new FolderViewLimited(userId, folder.getTitle(), folder.getNumber()));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new FolderList(fl));
*/