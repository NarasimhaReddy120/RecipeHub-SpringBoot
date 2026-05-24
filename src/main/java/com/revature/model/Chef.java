package com.revature.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.util.Objects;

/**
 * JPA entity representing a Chef (user) in the system.
 *
 * Replaces the original plain POJO; field names and semantics are identical.
 * Password is write-only in JSON (accepted in request bodies, never returned
 * in responses).  The isAdmin flag keeps the same JSON key "isAdmin" via an
 * explicit @JsonProperty so it matches the original model.
 */
@Entity
@Table(name = "chef")
public class Chef {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    /** Accepted in requests but never included in JSON responses. */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false, length = 100)
    private String password;

    /** Explicit key so Jackson serialises as "isAdmin" not "admin". */
    @JsonProperty("isAdmin")
    @Column(name = "is_admin")
    private boolean isAdmin;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Chef() {}

    public Chef(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public Chef(int id, String username, String email, String password, boolean isAdmin) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.isAdmin = isAdmin;
    }

    public Chef(String username, String email, String password, boolean isAdmin) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.isAdmin = isAdmin;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public boolean isAdmin() { return isAdmin; }
    public void setAdmin(boolean isAdmin) { this.isAdmin = isAdmin; }

    // ── Object overrides ──────────────────────────────────────────────────────

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Chef chef)) return false;
        return id == chef.id
                && Objects.equals(username, chef.username)
                && Objects.equals(email, chef.email)
                && Objects.equals(password, chef.password)
                && isAdmin == chef.isAdmin;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, username, email, password, isAdmin);
    }

    @Override
    public String toString() {
        return "Chef{id=" + id
                + ", username='" + username + '\''
                + ", email='" + email + '\''
                + ", isAdmin=" + isAdmin + '}';
    }
}
