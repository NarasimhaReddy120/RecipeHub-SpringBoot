package com.revature.model;

import jakarta.persistence.*;
import java.util.Objects;

/**
 * JPA entity representing an Ingredient.
 * Identical semantics to the original POJO.
 */
@Entity
@Table(name = "ingredient")
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(unique = true, nullable = false, length = 20)
    private String name;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Ingredient() {}

    public Ingredient(String name) { this.name = name; }

    public Ingredient(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // ── Object overrides ──────────────────────────────────────────────────────

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        Ingredient that = (Ingredient) other;
        return id == that.id && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }

    @Override
    public String toString() {
        return "Ingredient{id=" + id + ", name='" + name + "'}";
    }
}
