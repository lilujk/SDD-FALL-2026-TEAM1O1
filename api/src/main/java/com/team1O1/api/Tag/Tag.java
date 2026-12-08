package com.team1O1.api.Tag;

import jakarta.persistence.*;

/**
 * An object representing a tag for resource postings. It does not store the tagged resources.
 * This object contains the tag ID, tag name, and the ID of the tag's parent tag.
 */
@Entity
@Table(
    name = "tags",
    uniqueConstraints = {
        @UniqueConstraint(name = "tags_unique", columnNames = "name")
    }
)
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "name", length = 100, nullable = false, unique = true)
    private String name;

    @Column(name = "parent", nullable = false)
    private Integer parent;

    // Constructors
    /**
     * Constructs a new User object with no set values
     */
    public Tag() {
    }

    /**
     * Constructs a new Tag object
     * @param name the name of the new tag
     * @param parent the ID of the parent of the new tag
     */
    public Tag(String name, Integer parent) {
        this.name = name;
        this.parent = parent;
    }

    // Getters and Setters
    /**
     * Returns the tag's unique ID
     * @return the tag ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the tag's ID to the provided value
     * @param id the new tag ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the name of the tag
     * @return the tag name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the tag to the provided value
     * @param name the new tag name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the ID of the tag's parent
     * @return the parent tag ID
     */
    public Integer getParent() {
        return parent;
    }

    /**
     * Sets the tag's parent to the tag with the provided ID
     * @param parent the new parent tag ID
     */
    public void setParent(Integer parent) {
        this.parent = parent;
    }
}
