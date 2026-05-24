package com.revature.controller;

import com.revature.model.Chef;
import com.revature.service.AuthenticationService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for authentication operations.
 *
 * POST /register  – register a new chef account
 * POST /login     – log in and receive a Bearer token
 * POST /logout    – invalidate the current Bearer token
 */
@RestController
public class AuthenticationController {

    private final AuthenticationService authService;

    public AuthenticationController(AuthenticationService authService) {
        this.authService = authService;
    }

    // ── POST /register ────────────────────────────────────────────────────────

    /**
     * Register a new chef.
     *
     * 201 – chef registered; body contains the saved chef (no password).
     * 409 – username already taken.
     * 400 – invalid input (e.g. missing required field).
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Chef chef) {
        try {
            Chef registered = authService.registerChef(chef);
            if (registered != null) {
                return ResponseEntity.status(201).body(registered);
            }
            return ResponseEntity.status(409).body("Username already exists");
        } catch (Exception e) {
            return ResponseEntity.status(400).body("Invalid input: " + e.getMessage());
        }
    }

    // ── POST /login ───────────────────────────────────────────────────────────

    /**
     * Authenticate a chef.
     *
     * 200 – credentials valid; body is the raw token; Authorization header
     *        contains "Bearer {token}".
     * 401 – invalid username or password.
     */
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody Chef loginDetails) {
        String token = authService.login(loginDetails);
        if (token != null) {
            return ResponseEntity.ok()
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                    .body(token);
        }
        return ResponseEntity.status(401).body("Invalid username or password");
    }

    // ── POST /logout ──────────────────────────────────────────────────────────

    /**
     * Log out the chef identified by the Authorization header token.
     *
     * 200 – logged out successfully.
     * 401 – missing or invalid token.
     */
    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authHeader) {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (authService.getChefFromSessionToken(token) != null) {
                authService.logout(token);
                return ResponseEntity.ok("Logged out successfully");
            }
        }
        return ResponseEntity.status(401).body("Unauthorized");
    }
}
