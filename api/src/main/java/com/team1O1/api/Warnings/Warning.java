package com.team1O1.api.Warnings;

import jakarta.persistence.*;

/**
 * An object representing a the existence of a content warning on a specific resource posting.
 */
@Entity
@Table(
    name = "warnings"
)
public class Warning {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long Id;

    @Column(name = "tag_id", nullable = false, updatable = false)
    private Long warningId;

    @Column(name = "resource_id", nullable = false, updatable = false)
    private Long resourceId;


    // Constructors
    /**
     * Constructs an empty object
     */
    public Warning() {
    }

    /**
     * Constructs a new Warning object
     * @param warningId the warning that should be applied to the resource
     * @param resourceId the resource posting that the warning should be applied to
     */
    public Warning(Long warningId, Long resourceId) {
        this.Id = warningId;
        this.resourceId = resourceId;
    }

    // Getters and Setters
    /**
     * Returns the ID of the warning that is applied to the resource
     * @return this warning's ID
     */
    public Long getId() {
        return Id;
    }

    /**
     * Sets the warning that is applied to the resource to the warning with the provided ID
     * @param id the new warning ID
     */
    public void setTagId(Long id) {
        this.Id = id;
    }

    /**
     * Returns the ID of the resource posting that has the warning applied
     * @return the resource's ID
     */
    public Long getResourceId() {
        return resourceId;
    }

    /**
     * Sets the resource that has the warning applied to the resource with the provided ID
     * @param id the new resource ID
     */
    public void setResourceId(Long id) {
        this.resourceId = id;
    }

}
