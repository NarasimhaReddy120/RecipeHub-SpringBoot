package com.revature.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

/**
 * JPA entity for the RECIPE_INGREDIENT join table.
 *
 * Represents a many-to-many relationship between Recipe and Ingredient,
 * enriched with volume/unit/metric information.
 *
 * Fix 1: @JsonProperty("isMetric") added so Jackson serialises the field as
 *         "isMetric" not "metric" (Jackson strips the "is" prefix from boolean
 *         getters by default).
 *
 * Fix 2: volume column uses plain @Column(name = "vol") – precision/scale
 *         attributes only apply to BigDecimal, not Java double.
 *
 * Fix 3: @JsonBackReference on recipe prevents infinite recursion during
 *         serialisation AND tells Jackson to wire the parent Recipe back into
 *         this object during deserialisation (handled automatically by Jackson).
 */
@Entity
@Table(name = "recipe_ingredient")
public class RecipeIngredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    /** Back-reference to the owning Recipe – excluded from JSON output. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id", nullable = false)
    @JsonBackReference
    private Recipe recipe;

    /** The actual ingredient – always serialised. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;

    @Column(name = "vol")
    private double volume;

    @Column(nullable = false, length = 20)
    private String unit;

    /**
     * Fix: explicit @JsonProperty so Jackson uses "isMetric" as the JSON key,
     * matching the field name rather than stripping the "is" prefix.
     */
    @JsonProperty("isMetric")
    @Column(name = "is_metric")
    private boolean isMetric = false;

    // ── Constructors ──────────────────────────────────────────────────────────

    public RecipeIngredient() {}

    public RecipeIngredient(Recipe recipe, Ingredient ingredient,
                            double volume, String unit) {
        this.recipe     = recipe;
        this.ingredient = ingredient;
        this.volume     = volume;
        this.unit       = unit;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }

    public Recipe getRecipe()             { return recipe; }
    public void setRecipe(Recipe recipe)  { this.recipe = recipe; }

    public Ingredient getIngredient()     { return ingredient; }
    public void setIngredient(Ingredient ingredient) { this.ingredient = ingredient; }

    public double getVolume()             { return volume; }
    public void setVolume(double volume)  { this.volume = volume; }

    public String getUnit()               { return unit; }
    public void setUnit(String unit)      { this.unit = unit; }

    public boolean isMetric()             { return isMetric; }
    public void setMetric(boolean metric) { isMetric = metric; }
}
