package com.team1O1.api.Folder;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * An object representing a folder of resources. It does not store the resources themselves.
 * Contains the following information: folder ID, the user ID of the folder's creator, the folder
 * number, title, description, and creation time
 */
@Entity
@Table(
    name = "folders"
)
public class Folder {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "number", nullable = false)
    private Long number;
    
    @Column(name = "title", nullable = false, columnDefinition = "TEXT")
    private String title;
    
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "`create`", nullable = false) // `create` is a reserved word, so it's quoted
    private LocalDateTime created;
    
    /**
     * Constructs a new Folder object with no set values
     */
    public Folder() {}
    
    /**
     * Constructs a new Folder object and sets the creation time to the time the method was executed at
     * @param title the title of the new folder
     * @param userId the ID of the user that created this folder
     * @param description the description of the folder
     * @param number the folder number
     */
    public Folder(String title, Long userId, String description, Long number) {
    	this.title = title;
    	this.userId = userId;
    	this.description = description;
        this.number = number;
    	this.created = LocalDateTime.now();
    }
    
    /**
     * Sets the folder number to the provided value
     * @param l the new folder number
     */
    public void setNumber(Long l){
        this.number = l;
    }

    /**
     * Returns the folder number
     * @return the folder number
     */
    public Long getNumber(){
        return this.number;
    }

    /**
     * Returns the folder's unique ID number
     * @return this folder's ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the folder's ID number to the provided value
     * @param id the new folder ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the folder's title
     * @return the title of the folder
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the folder's title to the provided value
     * @param title the new title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns the user ID of the folder's author
     * @return the folder author's ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the folder's author to the user with the provided ID
     * @param userId the new author's user ID 
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Returns the folder's description
     * @return the description of the folder
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the folder's description to the provided value
     * @param description the new description
     */
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * Returns a {@link LocalDateTime} object representing the folder's creation time
     * @return an object representing the time the folder was created
     */
    public LocalDateTime getCreated() {
        return created;
    }

    /**
     * Sets the folder's time of creation to the provided value
     * @param created the new folder creation time
     */
    public void setCreated(LocalDateTime created) {
        this.created = created;
    }
    
}
