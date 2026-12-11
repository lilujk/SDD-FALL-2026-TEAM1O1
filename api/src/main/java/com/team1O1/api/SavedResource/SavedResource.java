package com.team1O1.api.SavedResource;

import java.time.LocalDateTime;

import jakarta.persistence.*;

/**
 * An object that specifies that a user saved a resource in a folder
 */
@Entity
@Table(
    name = "saved_resources"
)
public class SavedResource {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "saved_resource_id")
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "resource_id", nullable = false, updatable = false)
    private Long resourceId;

    @Column(name = "folder_id", nullable = false, updatable = false)
    private Long folderId;

    @Column(name = "created", nullable = false)
    private LocalDateTime created;
    

    /**
     * Constructs an empty object
     */
    // Constructors
    public SavedResource() {
    }

    /**
     * Constructs a new SavedResource object
     * @param userId the ID of the user that saved this resource
     * @param resourceId the ID of the resource that was saved
     * @param folderId the ID of the folder the resource was saved to
     */
    public SavedResource(Long userId, Long resourceId, Long folderId) {
        this.userId = userId;
        this.resourceId = resourceId;
        this.folderId =folderId;
        this.created = LocalDateTime.now();
    }

    // Getters and Setters
    /**
     * Returns the ID of the user that saved this resource
     * @return the user ID
     */
    public Long getuserId() {
        return userId;
    }

    /**
     * Sets the user that saved this resource to the user with the specified ID
     * @param id the new user ID
     */
    public void setuserId(Long id) {
        this.userId = id;
    }

    /**
     * Returns the ID of the resource that was saved
     * @return the resource ID
     */
    public Long getResourceId() {
        return resourceId;
    }

    /**
     * Sets the resource that was saved to the resource with the specified ID
     * @param id the new resource ID
     */
    public void setResourceId(Long id) {
        this.resourceId = id;
    }
    
    /**
     * Returns the ID of the folder that the resource was saved to
     * @return the folder ID
     */
    public Long getNumber(){
        return folderId;
    }

}
