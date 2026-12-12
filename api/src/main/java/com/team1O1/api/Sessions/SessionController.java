package com.team1O1.api.Sessions;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.team1O1.api.User.User;
import com.team1O1.api.User.UserRepository;
import jakarta.servlet.http.HttpSession;

// @CrossOrigin
/**
 * REST controller for logging in and out with a server-side session.
 * Logging in stores the user's ID in the session.
 */
@RestController
public class SessionController {
	// Design pattern - Dependency Injection: Spring Boot automatically generates
	// 	and injects each repository object via the @Autowired annotation
    @Autowired
    private UserRepository userRepository;

    // Create a session and store an attribute
    /**
     * Logs a user in by checking their username and password, then stores their ID
     * in the session.
     * POST /login
     *
     * @param session   the current HTTP session
     * @param loginForm the username and password
     * @return 200 OK if the login worked, 401 if the password is wrong, or 404 if
     *         no user has that
     *         username
     */
    @PostMapping("/login")
    public ResponseEntity<String> createSession(HttpSession session, @RequestBody LoginForm loginForm) {
        // Set a session attribute (e.g., username)
        String username = loginForm.getName();
        String password = loginForm.getPassword();
        List<User> user = userRepository.findByUsername(username);
        if (user.size() != 0) {
            User u = user.getFirst();
            if (u.getPassword().equals(password)) {
                session.setAttribute("userId", u.getId());
                System.out.println("logging in");
                return new ResponseEntity<>("{}", HttpStatus.OK);

            }
            return new ResponseEntity<>("", HttpStatus.UNAUTHORIZED);
        }
        // set userid
        // Retrieve and return the session ID
        return new ResponseEntity<>("", HttpStatus.NOT_FOUND);
    }

    // Retrieve session attribute
    /**
     * Checks whether the current session belongs to a logged-in user.
     * GET /session
     *
     * @param session the current HTTP session
     * @return 200 OK with {@code {"session": true, "userId": <id>}} if logged in,
     *         or {@code {"session": false}} if not
     */
    @GetMapping("/session")
    public ResponseEntity<String> getSession(HttpSession session) {
        // Get the session attribute (username)
        Long userId = (Long) session.getAttribute("userId");

        // If no session exists, return an error message
        if (userId == null) {
            return new ResponseEntity<>("{\"session\": false}", HttpStatus.OK);

        }

        // Return session data to the client
        return new ResponseEntity<>("{\"session\": true, \"userId\": " + userId + "}", HttpStatus.OK);
    }

    // Invalidate the session
    /**
     * Logs the user out by ending the session.
     * POST /logout
     *
     * @param session the current HTTP session
     * @return the message "Logged out"
     */
    @PostMapping("/logout")
    public String invalidateSession(HttpSession session) {
        // Invalidate the session
        session.invalidate();
        return "Logged out";
    }
}