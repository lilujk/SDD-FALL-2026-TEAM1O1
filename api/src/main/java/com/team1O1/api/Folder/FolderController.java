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


@RestController
@RequestMapping ("/user")
public class FolderController{
//===================== Repositories =====================
    @Autowired
    private FolderRepository folderRepository;
    @Autowired
    private SavedResourcedRepository savedRepository;

//================== Helper Records and Functions ============================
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

//=========================== Routes ==============================
    //POST /user/{userId}/folder
    @PostMapping(path = "/{userId}/folder", consumes = "application/json")
    public void postFolder(@PathVariable int userId, @RequestBody Folder folder){
        Long i = folderRepository.countByUserId(userId);
        folder.setNumber(i);
        folderRepository.save(folder);
    }  

    //Get /user/{userId}/folder
    @GetMapping("/{userId}/folder")
    public ResponseEntity<FolderList> getFolderList(@PathVariable Long userId){
        List<Folder> f = folderRepository.findByUserId(userId);
        List<FolderViewLimited> fl = new ArrayList<>();
        for (Folder folder : f) {
            fl.add(new FolderViewLimited(userId, folder.getTitle(), folder.getNumber()));
        }
        return ResponseEntity.status(HttpStatus.OK).body(new FolderList(fl));
    }
    
    //Get /user/{userId}/folder/{folderId}
    @GetMapping(path = "/{userId}/folder/{folderId}")
    public ResponseEntity<FolderView> getFolder(@PathVariable Long userId, @PathVariable Long folderId){
        Folder f = folderRepository.findByNumberAndUserId(folderId,userId);
        List<Long> saved = savedRepository.findByUserIdAndFolderId(userId, folderId).stream().map(SavedResource::getResourceId).toList();
        FolderView fv = new FolderView(f.getId(),f.getTitle(),saved,f.getCreated());
        return ResponseEntity.status(HttpStatus.OK).body(fv);
   
    }  

}