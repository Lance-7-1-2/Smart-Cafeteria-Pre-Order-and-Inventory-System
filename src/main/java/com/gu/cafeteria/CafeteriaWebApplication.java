package com.gu.cafeteria;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Greenfield University Smart Cafeteria — Spring Boot Web Application.
 *
 * <p>Starts an embedded Tomcat server on port 8080.
 * Open http://localhost:8080 in your browser after starting.
 */
@SpringBootApplication
public class CafeteriaWebApplication {

  public static void main(String[] args) {
    SpringApplication.run(CafeteriaWebApplication.class, args);
  }
}
