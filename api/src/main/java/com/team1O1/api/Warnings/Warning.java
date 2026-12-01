package com.team1O1.api.Warnings;

import jakarta.persistence.*;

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
    public Warning() {
    }

    public Warning(Long warningId, Long resourceId) {
        this.Id = warningId;
        this.resourceId = resourceId;
    }

    // Getters and Setters
    public Long getId() {
        return Id;
    }

    public void setTagId(Long id) {
        this.Id = id;
    }

    public Long getResourceId() {
        return resourceId;
    }

    public void setResourceId(Long id) {
        this.resourceId = id;
    }

}
