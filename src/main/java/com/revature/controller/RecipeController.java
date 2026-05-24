package com.revature.controller;

import com.revature.dto.PageResponse;
import com.revature.model.Chef;
import com.revature.model.Recipe;
import com.revature.service.AuthenticationService;
import com.revature.service.RecipeService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST controller for Recipe operations.
 *
 * GET    /recipes             – list / search (pagination supported)
 * GET    /recipes/{id}        – fetch one recipe (public)
 * POST   /recipes             – create (requires valid Bearer token)
 * PUT    /recipes/{id}        – update (requires valid Bearer token)
 * DELETE /recipes/{id}        – delete (admin only – AdminInterceptor)
 */
@RestController
@RequestMapping("/recipes")
public class RecipeController {

    private final RecipeService         recipeService;
    private final AuthenticationService authService;

    public RecipeController(RecipeService recipeService,
                            AuthenticationService authService) {
        this.recipeService = recipeService;
        this.authService   = authService;
    }

    // ── GET /recipes ──────────────────────────────────────────────────────────

    /**
     * List or search recipes.
     *
     * Params:
     *   name          – non-paginated search in name & instructions
     *   term          – paginated search term
     *   page          – 1-based page number (default 1)
     *   pageSize      – items per page (default 10)
     *   sortBy        – field name (default "name")
     *   sortDirection – "asc" or "desc" (default "asc")
     */
    @GetMapping
    public ResponseEntity<?> fetchAllRecipes(
            @RequestParam(required = false)          String name,
            @RequestParam(required = false)          String term,
            @RequestParam(defaultValue = "1")        int    page,
            @RequestParam(defaultValue = "10")       int    pageSize,
            @RequestParam(defaultValue = "name")     String sortBy,
            @RequestParam(defaultValue = "asc")      String sortDirection) {

        if (name != null) {
            List<Recipe> recipes = recipeService.searchRecipes(name);
            if (recipes == null || recipes.isEmpty()) {
                return ResponseEntity.status(404).body("No recipes found");
            }
            return ResponseEntity.ok(recipes);
        }

        PageResponse<Recipe> result =
                recipeService.searchRecipes(term, page, pageSize, sortBy, sortDirection);
        return ResponseEntity.ok(result);
    }

    // ── GET /recipes/{id} ─────────────────────────────────────────────────────

    /** Public. 200 found / 404 not found. */
    @GetMapping("/{id}")
    public ResponseEntity<?> fetchRecipeById(@PathVariable int id) {
        return recipeService.findRecipe(id)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(404).body("Recipe not found"));
    }

    // ── POST /recipes ─────────────────────────────────────────────────────────

    /**
     * Create a new recipe. Requires a valid Bearer token.
     *
     * If the request body omits "author", the logged-in chef becomes the author.
     *
     * 201 – created.
     * 401 – missing/invalid token.
     */
    @PostMapping
    public ResponseEntity<?> createRecipe(
            @RequestBody Recipe recipe,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authHeader) {

        Chef chef = resolveChef(authHeader);
        if (chef == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        if (recipe.getAuthor() == null) {
            recipe.setAuthor(chef);
        }

        recipeService.saveRecipe(recipe);
        return ResponseEntity.status(201).body(recipe);
    }

    // ── PUT /recipes/{id} ─────────────────────────────────────────────────────

    /**
     * Update name, instructions, and/or author of an existing recipe.
     *
     * FIX: the previous version passed the full deserialized body to saveRecipe(),
     * which caused two problems:
     *   1. An empty ingredients list (omitted from JSON) would delete all existing
     *      RecipeIngredients due to orphanRemoval=true.
     *   2. Any ingredients included would be detached entities → JPA error.
     *
     * The fix: load the existing managed Recipe, patch only the supplied fields,
     * and save it back. The ingredients list is never touched here.
     *
     * 200 – updated.
     * 401 – missing/invalid token.
     * 404 – recipe not found.
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateRecipe(
            @PathVariable int id,
            @RequestBody Recipe patch,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authHeader) {

        if (resolveChef(authHeader) == null) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        Optional<Recipe> existingOpt = recipeService.findRecipe(id);
        if (existingOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Recipe not found");
        }

        Recipe existing = existingOpt.get();

        // Patch only the fields that were provided
        if (patch.getName() != null && !patch.getName().isBlank()) {
            existing.setName(patch.getName());
        }
        if (patch.getInstructions() != null && !patch.getInstructions().isBlank()) {
            existing.setInstructions(patch.getInstructions());
        }
        if (patch.getAuthor() != null && patch.getAuthor().getId() != 0) {
            existing.setAuthor(patch.getAuthor()); // RecipeService.saveRecipe resolves managed entity
        }

        // NOTE: ingredients are NOT updated here – use a dedicated
        // RecipeIngredient endpoint if ingredient management is needed.

        recipeService.saveRecipe(existing);
        return ResponseEntity.ok(existing);
    }

    // ── DELETE /recipes/{id} ──────────────────────────────────────────────────

    /**
     * Delete a recipe. Admin only (enforced by AdminInterceptor before this runs).
     *
     * 200 – deleted.
     * 404 – not found.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRecipe(@PathVariable int id) {
        if (recipeService.findRecipe(id).isEmpty()) {
            return ResponseEntity.status(404).body("Recipe not found");
        }
        recipeService.deleteRecipe(id);
        return ResponseEntity.ok("Recipe deleted successfully");
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private Chef resolveChef(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        return authService.getChefFromSessionToken(authHeader.substring(7));
    }
}
