package com.team1O1.api.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.team1O1.api.Taggings.Tagging;
import com.team1O1.api.Taggings.TaggingsRepository;

// @RequestMapping("/tag")
/**
 * REST controller for creating tags, tagging resources and looking up tags.
 * All routes are under {@code /tag}.
 */
@RestController
public class TagController {
    // ========================= Repositories ===================================
	// Design pattern - Dependency Injection: Spring Boot automatically generates
	// 	and injects each repository object via the @Autowired annotation
    @Autowired
    private TagRepository tagRepository;
    @Autowired
    private TaggingsRepository taggingsRepository;

    // post list of tags
    // add request body definition
    // POST /tag/{resourceId}/{tags} e.g. POST /tags/2/watercolor+painting
    /**
     * Tags a resource with one or more tag names, creating any tags that don't
     * exist yet.
     * New tags are created as top-level tags.
     * POST /tag/{resourceId}/{tags}, for example POST /tag/2/watercolor+painting
     *
     * @param resourceId the ID of the resource to tag
     * @param tags       tag names separated by "+"; blank names are skipped
     * @return 200 OK
     */
    @PostMapping("/tag/{resourceId}/{tags}")
    public ResponseEntity<String> sendTags(@PathVariable("resourceId") Long resourceId,
            @PathVariable("tags") String tags) {
        for (String raw : tags.split("\\+")) { // correct + char
            String s = raw.trim();
            if (s.isEmpty())
                continue;

            Tag t = tagRepository.findByName(s).stream().findFirst()
                    .orElseGet(() -> tagRepository.save(new Tag(s, 0))); // 0 = top-level

            taggingsRepository.save(new Tagging(t.getId(), resourceId));
        }
        return ResponseEntity.ok().build();
    }

    //
    // GET /tag/name/{name} -> 200 Tag | 404
    /**
     * Finds a tag by its name.
     * GET /tag/name/{name}
     *
     * @param name the tag's name; spaces at either end are ignored
     * @return 200 OK with the tag, or 404 if no tag has that name
     */
    @GetMapping("/tag/name/{name}")
    public ResponseEntity<Tag> getTagByName(@PathVariable("name") String name) {
        return tagRepository.findByName(name.trim()).stream()
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /tag/{tagId} -> 200 Tag | 404
    /**
     * Finds a tag by its ID.
     * GET /tag/{tagId}
     *
     * @param tagId the ID of the tag
     * @return 200 OK with the tag, or 404 if it doesn't exist
     */
    @GetMapping("/tag/{tagId}")
    public ResponseEntity<Tag> getTag(@PathVariable("tagId") Integer tagId) {
        return tagRepository.findById(tagId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
