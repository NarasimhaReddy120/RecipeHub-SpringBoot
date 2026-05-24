package com.revature.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity representing a Recipe.
 *
 * Relationships:
 *   – author  : Many recipes → one Chef  (chef_id FK)
 *   – ingredients : One recipe → many RecipeIngredients (cascade ALL, orphan removal)
 *
 * @JsonManagedReference on ingredients pairs with @JsonBackReference on
 * RecipeIngredient.recipe to handle the bidirectional serialisation safely.
 */
@Entity
@Table(name = "recipe")
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(unique = true, nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 500)
    private String instructions;

    /** The chef who authored this recipe. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "chef_id", nullable = false)
    private Chef author;

    /** All ingredients used in this recipe, loaded eagerly so they
     *  are always available without an open Session. */
    @OneToMany(
            mappedBy = "recipe",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    // ── Constructors ──────────────────────────────────────────────────────────

    public Recipe() {}

    public Recipe(String name) { this.name = name; }

    public Recipe(String name, String instructions) {
        this.name = name;
        this.instructions = instructions;
    }

    public Recipe(int id, String name, String instructions, Chef author) {
        this.id = id;
        this.name = name;
        this.instructions = instructions;
        this.author = author;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public Chef getAuthor() { return author; }
    public void setAuthor(Chef author) { this.author = author; }

    public List<RecipeIngredient> getIngredients() { return ingredients; }
    public void setIngredients(List<RecipeIngredient> ingredients) { this.ingredients = ingredients; }

    // ── Object overrides ──────────────────────────────────────────────────────

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Recipe recipe = (Recipe) obj;
        return id == recipe.id && name.equals(recipe.name);
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 31 * result + id;
        result = 31 * result + (name != null ? name.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Recipe{id=" + id
                + ", name='" + name + '\''
                + ", instructions='" + instructions + '\''
                + ", author=" + (author != null ? author.getUsername() : "Unknown") + '}';
    }
}
