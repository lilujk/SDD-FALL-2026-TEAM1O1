package com.team1O1.api.History;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * An object that represents an item in a user's resource viewing history
 */
@Entity
@Table(name = "history")
public class History {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "resource_id", nullable = false)
    private Long resourceId;

    @Column(name = "viewed", nullable = false)
    private LocalDateTime viewed;

    /**
     * Constructs an empty object
     */
    public History() {
    }

    /**
     * Constructs a new History object
     * 
     * @param userId     the ID of the user that viewed the resource
     * @param resourceId the ID of the resource that the user viewed
     */
    public History(Long userId, Long resourceId) {
        this.userId = userId;
        this.resourceId = resourceId;
    }

    /**
     * Returns this object's unique ID
     * 
     * @return this object's ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Returns the ID of the user that viewed the resource
     * 
     * @return the user's ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Returns the ID of the resource that was viewed
     * 
     * @return the resource's ID
     */
    public Long getResourceId() {
        return resourceId;
    }

    /**
     * Returns a {@link LocalDateTime} object representing when the resource was
     * viewed
     * 
     * @return an object representing the time the user viewed the resource
     */
    public LocalDateTime getViewed() {
        return viewed;
    }

    /**
     * Sets when the user last viewed the resource in this history entry.
     *
     * @param viewed the date and time the resource was last viewed
     */
    public void setViewed(LocalDateTime viewed) {
        this.viewed = viewed;
    }
}