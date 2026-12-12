package com.team1O1.api.Resource;

import java.time.LocalDateTime;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Converter;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * An object representing a resource posting on the website. Stores the
 * following information:
 * resource ID, title, author ID, description, link to the resource, whether it
 * has been approved,
 * whether the link has been validated, the access level, and the post creation
 * time
 */
@Entity
@Table(name = "resources")
public class Resource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id; // int(10) unsigned

    @Column(name = "title", nullable = false, columnDefinition = "TEXT")
    private String title;

    @Column(name = "user_id", nullable = false)
    private Long userId; // int(10) unsigned

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "link", nullable = false, columnDefinition = "TEXT")
    private String link;

    @Convert(converter = Resource.BinaryBooleanConverter.class)
    @Column(name = "approved", nullable = false, columnDefinition = "BINARY(1)")
    private Boolean approved = false; // binary(1), '0' / '1'

    @Column(name = "validate_link", nullable = false, columnDefinition = "TINYINT(1) DEFAULT 0")
    private Boolean validateLink = false;
    /**
     * Access type: 0 free, 1 free registration required, 2 freemium, 3
     * premium.
     */
    @Column(name = "free", nullable = false, columnDefinition = "TINYINT(3) UNSIGNED")
    private Integer access = 0; // tinyint(3) unsigned

    // column_name TINYINT UNSIGNED NOT NULL CHECK (column_name BETWEEN 0 AND 11)
    @Column(name = "medium_tag", columnDefinition = "TINYINT UNSIGNED CHECK (medium_tag BETWEEN 0 AND 11)")
    private Integer medium = 0;

    @Column(name = "warning_tag", columnDefinition = "TINYINT UNSIGNED NULL CHECK (warning_tag BETWEEN 0 AND 15)")
    private Integer warning = null;

    @Column(name = "`create`", nullable = false) // `create` is a reserved word, so it's quoted
    private LocalDateTime created;

    /**
     * Constructs a new Resource object with no set values
     */
    public Resource() {
    }

    /**
     * Constructs a new Resource object. Sets the creation time to the time the
     * method was executed
     * at and marks the link as not validated.
     * 
     * @param title       the title of the new resource posting
     * @param userId      the user ID of the author of the new resource posting
     * @param description a user-provided description of the new resource posting
     * @param link        the link to the resource
     * @param approved    whether the new resource posting has been approved by a
     *                    member of staff
     * @param access      the paid access level of the resource
     * @param medium      an integer corresponding to the medium that the resource
     *                    is available as
     */
    public Resource(String title, Long userId, String description, String link, Boolean approved, Integer access,
            Integer medium) {
        this.title = title;
        this.userId = userId;
        this.description = description;
        this.link = link;
        this.approved = approved;
        this.access = access;
        this.medium = medium;
        // this.warning = warning;
        this.created = LocalDateTime.now();

    }

    /**
     * Returns the resource posting's unique ID number
     * 
     * @return this resource's ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the resource posting's ID to the provided value
     * 
     * @param id the new resource ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the resource posting's title
     * 
     * @return the title of the posting
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the resource posting's title to the provided value
     * 
     * @param title the new title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns the user ID of the user who created the resource posting
     * 
     * @return the author's user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Sets the author of the resource posting to the user with the provided ID
     * 
     * @param userId the user ID of the new user
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Returns the user-provided description of the resource
     * 
     * @return the resource description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the resource to the provided value
     * 
     * @param description the new resource description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the resource's link
     * 
     * @return the link to the resource
     */
    public String getLink() {
        return link;
    }

    /**
     * Sets the resource's linked web page to the provided value
     * 
     * @param link the new resource link
     */
    public void setLink(String link) {
        this.link = link;
    }

    /**
     * Returns {@code true} if the resource has been approved by staff; returns
     * {@code false} if
     * not
     * 
     * @return whether the resource has been approved
     */
    public Boolean getApproved() {
        return approved;
    }

    /**
     * Sets the approval status of the resource to the provided boolean value
     * 
     * @param approved {@code true} if the resource should be marked as approved;
     *                 {@code false} if
     *                 the resource should be marked as not approved
     */
    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    /**
     * Returns {@code true} if the link has been validated recently; returns
     * {@code false} if not
     * 
     * @return whether the resource has been validated recently
     */
    public Boolean getValidateLink() {
        return validateLink;
    }

    /**
     * Sets the validation of the status to the provided boolean value
     * 
     * @param validateLink {@code true} if the resource should be marked as
     *                     validated; {@code
     * false}           if it should be marked as not validated
     */
    public void setValidateLink(Boolean validateLink) {
        this.validateLink = validateLink;
    }

    /**
     * Returns information on whether payment is required to access the linked
     * resource.
     * <br>
     * <ul>
     * <li>Returns {@code 0} if the resource is free to access</li>
     * <li>Returns {@code 1} if the resource requires free registration to
     * access</li>
     * <li>Returns {@code 2} if the resource requires a paid subscription to
     * access</li>
     * <li>Returns {@code 3} if the resource requires a separate non-subscription
     * payment to
     * access</li>
     * </ul>
     * 
     * @return information on payments required to access the resource
     */
    public Integer getAccess() {
        return access;
    }

    /**
     * Updates the resource posting to inform users whether or not payment is
     * required to access
     * the resource
     * <br>
     * <ul>
     * <li>Pass {@code 0} if the resource is free to access</li>
     * <li>Pass {@code 1} if the resource requires free registration to access</li>
     * <li>Pass {@code 2} if the resource requires a paid subscription to
     * access</li>
     * <li>Pass {@code 3} if the resource requires a separate non-subscription
     * payment to access</li>
     * </ul>
     * 
     * @param access the value representing the level of payment required to access
     *               the resource
     */
    public void setAccess(Integer access) {
        this.access = access;
    }

    /**
     * Returns the resource's medium type (0-11).
     *
     * @return the medium value
     */
    public Integer getMedium() {
        return medium;
    }

    /**
     * Sets the resource's medium type.
     *
     * @param medium a value from 0 to 11
     */
    public void setMedium(Integer medium) {
        this.medium = medium;
    }

    /**
     * Returns the resource's warning type (0-3).
     *
     * @return the warning value
     */
    public Integer getWarning() {
        return warning;
    }

    /**
     * Sets the resource's warning type.
     *
     * @param warning a value from 0 to 3
     */
    public void setWarning(Integer warning) {
        this.warning = warning;
    }

    /**
     * Returns a {@link LocalDateTime} object representing the resource posting's
     * creation time
     * 
     * @return an object representing the time the resource posting was created
     */
    public LocalDateTime getCreated() {
        return created;
    }

    /**
     * Sets the resource posting's time of creation to the provided value
     * 
     * @param created the new resource posting creation time
     */
    public void setCreated(LocalDateTime created) {
        this.created = created;
    }

    /**
     * Maps the BINARY(1) `approved` column, which holds the ASCII characters '0' /
     * '1'
     * (the schema default x'30' is '0'), to a Java Boolean.
     */
    @Converter
    public static class BinaryBooleanConverter implements AttributeConverter<Boolean, byte[]> {

        /** Constructs a new BinaryBooleanConverter */
        public BinaryBooleanConverter() {
        }

        @Override
        public byte[] convertToDatabaseColumn(Boolean value) {
            if (value == null)
                return null;
            return new byte[] { (byte) (value ? '1' : '0') };
        }

        @Override
        public Boolean convertToEntityAttribute(byte[] dbData) {
            if (dbData == null || dbData.length == 0)
                return null;
            return dbData[0] == '1' || dbData[0] == 1;
        }
    }

}
