package org.example.server.service;

/**
 * Minimal AuthService for homework project.
 *
 * Controllers only need a way to validate an incoming token and get the userId.
 * Real security is out of scope.
 */
public interface AuthService {

    /**
     * Validate token and return userId.
     * Implementations can throw RuntimeException for invalid token.
     */
    String validateToken(String token);
}
