package com.team1O1.api.ResourceLikes;

import jakarta.persistence.*;

/**
 * An object that represents a like by a user on a specific resource posting
 */
@Entity
@Table(name = "likes_resources")
public class ResourceLike {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO) // was AUTO
    @Column(name = "like_resource_id")
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "resource_id", nullable = false, updatable = false)
    private Long resourceId;

    /**
     * Constructs an empty object
     */
    public ResourceLike() {
    }

    /**
     * Constructs a new ResourceLike object
     * @param userId the user that liked the resource posting
     * @param resourceId the resource posting that was liked
     */
    public ResourceLike(Long userId, Long resourceId) {
        this.userId = userId;
        this.resourceId = resourceId;
    }

    /**
     * Returns this object's unique ID
     * @return this object's ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the ID of the user that liked the posting
     * @return the user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the user that liked the posting to the user with the provided ID
     * @param userId the new user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Returns the ID of the liked resource posting
     * @return the resource ID
     */
    public Long getResourceId() {
        return resourceId;
    }

    /**
     * Sets the resource posting that was liked to the resource posting with the provided ID
     * @param resourceId the new resource ID
     */
    public void setResourceId(Long resourceId) {
        this.resourceId = resourceId;
    }
}