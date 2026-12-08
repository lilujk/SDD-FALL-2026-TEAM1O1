package com.team1O1.api.User;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * An object representing a user of the website. This object stores essential information
 * such as user ID, username, password, email, biography, and creation timestamp.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, columnDefinition = "TEXT")
    private String username;

    @Column(name = "email", nullable = false, length = 100)
    private String email;

    @Column(name = "password", nullable = false, length = 100)
    private String password;

    @Column(name = "bio", columnDefinition = "MEDIUMTEXT")
    private String bio;

    @Column(name = "created")
    private LocalDateTime created;

    // Constructors
    /**
     * Constructs a new User object with no set values
     */
    public User(){}
    /**
     * Constructs a new User object and sets the creation time to the time the method was executed at
     * @param username the new user's username
     * @param email the email to store for the new user
     * @param password the new user's login password
     * @param bio the biography field for the new user
     */
    public User(String username, String email, String password, String bio) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.bio = bio;
        this.created = LocalDateTime.now();
    }

    // Getters and Setters

    /**
     * Returns the user's unique ID number
     * @return this user's ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the user's ID to the provided value
     * @param id the new user ID
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the user's username
     * @return this user's username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the user's username to the provided value
     * @param username the new username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the email address set by the user
     * @return the user's stored email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the user's stored email address to the provided value
     * @param email the new email address to store
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns the user's login password
     * @return the user's password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the user's password to the provided value
     * @param password the new login password to store
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns the user's profile biography text
     * @return the user's biography text
     */
    public String getBio() {
        return bio;
    }

    /**
     * Sets the user's biography to the provided value
     * @param bio the new biography
     */
    public void setBio(String bio) {
        this.bio = bio;
    }

    /**
     * Returns a {@link LocalDateTime} object representing the account's creation time
     * @return an object representing the time the user account was created
     */
    public LocalDateTime getCreated() {
        return created;
    }

    /**
     * Sets the user's time of account creation to the provided value
     * @param created the new account creation time
     */
    public void setCreated(LocalDateTime created) {
        this.created = created;
    }
}
