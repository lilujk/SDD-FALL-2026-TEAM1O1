package com.team1O1.api.Sessions;

/**
 * A record&dash;like class used to store a user's login attempt
 */
public class LoginForm {
    private String username;
    private String password;

    /**
     * Creates a new login record
     * 
     * @param username the username supplied by the end user
     * @param password the password supplied by the end user
     */
    public LoginForm (String username, String password) {
        this.username = username;
        this.password = password;
    }
    
    /**
     * Gets the username used in this login attempt
     * 
     * @return the username string
     */
    public String getName() {
        return username;
    }
    
    /**
     * Gets the password used in this login attempt
     * 
     * @return the password string
     */
    public String getPassword() {
        return password;
    }

}