package com.team1O1.api.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.team1O1.api.Taggings.Tagging;
import com.team1O1.api.Taggings.TaggingsRepository;

@RestController
// @RequestMapping("/tag")
public class TagController {
    // ========================= Repositories ===================================
    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private TaggingsRepository taggingsRepository;

    // post list of tags
    // add request body definition
    // POST /tag/{resourceId}/{tags} e.g. POST /tags/2/watercolor+painting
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

    @GetMapping("/tag/name/{name}")
    public ResponseEntity<Tag> getTagByName(@PathVariable("name") String name) {
        return tagRepository.findByName(name.trim()).stream()
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /tag/{tagId} -> 200 Tag | 404
    @GetMapping("/tag/{tagId}")
    public ResponseEntity<Tag> getTag(@PathVariable("tagId") Integer tagId) {
        return tagRepository.findById(tagId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /*
     * Set<String> result = list.stream()
     * .distinct()
     * .filter(otherList::contains)
     * .collect(Collectors.toSet());
     * 
     */
}
