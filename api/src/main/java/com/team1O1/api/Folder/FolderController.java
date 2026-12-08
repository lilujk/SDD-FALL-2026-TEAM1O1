package com.team1O1.api.Folder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.team1O1.api.Resource.ResourceRepository;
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


@RestController
@RequestMapping ("/user")
public class FolderController{
    @Autowired
    private FolderRepository folderRepository;
    @Autowired
    private SavedResourcedRepository savedRepository;

    private static final LocalDateTime NOW = LocalDateTime.of(2025, 11, 13, 0, 0);


    /** Folder. contents: IDs of the saved resources. created: seconds since the Unix epoch. */
    public record FolderView(
            @JsonProperty("Id") Long id,
            String title,
            List<Long> contents,
            LocalDateTime created) {}

    public record FolderViewLimited(
        @JsonProperty("userId") Long id,
        String title,
        Long folderNumber
    ){}
    public record FolderList(
            List<FolderViewLimited> folders){}

    @PostMapping(path = "/{userId}/folder", consumes = "application/json")
    public void postFolder(@PathVariable int userId, @RequestBody Folder folder){
        Long i = folderRepository.countByUserId(userId);
        folder.setNumber(i);
        folderRepository.save(folder);
    }  

    @GetMapping("/{userId}/folder")
    public ResponseEntity<FolderList> getFolderList(@PathVariable Long userId){
        List<Folder> f = folderRepository.findByUserId(userId);
        List<FolderViewLimited> fl = new ArrayList<>();
        for (Folder folder : f) {
            fl.add(new FolderViewLimited(userId, folder.getTitle(), folder.getNumber()));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new FolderList(fl));
    }
    @GetMapping(path = "/{userId}/folder/{id}")
    public ResponseEntity<FolderView> getFolder(@PathVariable Long userId, @PathVariable Long id){

        // TODO: implement
        Folder f = folderRepository.findByNumberAndUserId(id,userId);
        List<Long> saved = savedRepository.findByUserIdAndFolderId(userId, id).stream().map(SavedResource::getResourceId).toList();
        FolderView fv = new FolderView(f.getId(),f.getTitle(),saved,f.getCreated());
        return ResponseEntity.status(HttpStatus.OK).body(fv);
   
    } 

    @PatchMapping(path = "/{userId}/folder/{id}")
    public void updateFolder(@PathVariable int userId, @PathVariable int id){
        
    } 

     /** DELETE /folder/{folderID}. Requires login; 403 unless you created the folder. */
    @DeleteMapping("/{userId}/folder/{id}")
    public void delete(@PathVariable("folderId") Integer folderId) {
        // TODO: implement
        // return ResponseEntity.noContent().build();
    }   

}