package com.team1O1.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the 1O1 API, a Spring Boot application.
 */
@SpringBootApplication
public class ApiApplication {

	/**
	 * Starts the application.
	 *
	 * @param args command-line arguments, passed to Spring Boot
	 */
	public static void main(String[] args) {
		SpringApplication.run(ApiApplication.class, args);
		// add db connection stuff
	}

}
