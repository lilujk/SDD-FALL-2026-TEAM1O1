package com.team1O1.api.Taggings;

import jakarta.persistence.*;

/**
 * An object that represents the application of a tag to a resource
 */
@Entity
@Table(
    name = "taggings"
)
public class Tagging {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long taggingId;

    @Column(name = "tag_id", nullable = false, updatable = false)
    private Long tagId;

    @Column(name = "resource_id", nullable = false, updatable = false)
    private Long resourceId;


    // Constructors
    /**
     * Constructs an empty object
     */
    public Tagging() {
    }

    /**
     * Constructs a new Tagging object
     * @param tagId the ID of the tag that is being applied to the resource
     * @param resourceId the ID of the resource that the tag is being applied to
     */
    public Tagging(Long tagId, Long resourceId) {
        this.tagId = tagId;
        this.resourceId = resourceId;
    }

    // Getters and Setters
    /**
     * Returns the ID of the tag that was applied
     * @return the tag's ID
     */
    public Long getTagId() {
        return tagId;
    }

    /**
     * Sets the applied tag to the tag with the specified ID
     * @param id the new tag ID
     */
    public void setTagId(Long id) {
        this.tagId = id;
    }

    /**
     * Returns the ID of the resource that the tag was applied to
     * @return the resource's ID
     */
    public Long getResourceId() {
        return resourceId;
    }

    /**
     * Sets the resource that was tagged to the resource with the specified ID
     * @param id the new resource ID
     */
    public void setResourceId(Long id) {
        this.resourceId = id;
    }

}
