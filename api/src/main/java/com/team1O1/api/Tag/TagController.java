package com.team1O1.api.Tag;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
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
    // POST /tags/{resourceId}/{tags} e.g. POST /tags/2/watercolor+painting
    @PostMapping("/tags/{resourceId}/{tags}")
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
