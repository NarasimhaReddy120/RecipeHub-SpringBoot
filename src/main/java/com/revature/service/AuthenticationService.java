package com.revature.service;

import com.revature.model.Chef;
import com.revature.repository.ChefRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles login, logout, and registration using an in-memory session map,
 * exactly as the original AuthenticationService did.
 *
 * Fixes vs. original:
 *   - ConcurrentHashMap for thread safety (original used plain HashMap).
 *   - getChefFromSessionToken() used directly from the Authorization header
 *     instead of the broken "join all keys" approach in the original.
 *   - @Transactional on registerChef() so the duplicate-check + save are
 *     atomic within one DB transaction.
 */
@Service
public class AuthenticationService {

    /**
     * Active sessions: token → logged-in Chef.
     * ConcurrentHashMap ensures thread safety without external synchronisation.
     */
    public static final Map<String, Chef> loggedInUsers = new ConcurrentHashMap<>();

    private final ChefRepository chefRepository;

    public AuthenticationService(ChefRepository chefRepository) {
        this.chefRepository = chefRepository;
    }

    /**
     * Authenticate a chef. On success, stores a UUID token in {@link #loggedInUsers}
     * and returns it.
     *
     * @param loginDetails a Chef containing username and password
     * @return session token, or {@code null} if credentials are wrong
     */
    @Transactional(readOnly = true)
    public String login(Chef loginDetails) {
        return chefRepository.findByUsername(loginDetails.getUsername())
                .filter(c -> c.getPassword().equals(loginDetails.getPassword()))
                .map(c -> {
                    String token = UUID.randomUUID().toString();
                    loggedInUsers.put(token, c);
                    return token;
                })
                .orElse(null);
    }

    /**
     * Invalidate the session token (log out).
     *
     * @param token the raw Bearer token (without "Bearer " prefix)
     */
    public void logout(String token) {
        loggedInUsers.remove(token);
    }

    /**
     * Register a new chef. Returns {@code null} if the username is already taken.
     *
     * @param chef chef to register (id should be 0 / unset)
     * @return saved chef with generated id, or null on duplicate username
     */
    @Transactional
    public Chef registerChef(Chef chef) {
        if (chefRepository.findByUsername(chef.getUsername()).isPresent()) {
            return null;
        }
        return chefRepository.save(chef);
    }

    /**
     * Look up the chef for a session token.
     *
     * @param token raw Bearer token
     * @return Chef, or {@code null} if token is not active
     */
    public Chef getChefFromSessionToken(String token) {
        if (token == null) return null;
        return loggedInUsers.get(token);
    }
}
