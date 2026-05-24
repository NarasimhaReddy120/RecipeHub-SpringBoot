package com.revature.controller;

import com.revature.dto.PageResponse;
import com.revature.model.Ingredient;
import com.revature.service.IngredientService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST controller for Ingredient operations.
 *
 * GET    /ingredients             – list / search (pagination supported)
 * GET    /ingredients/{id}        – fetch one ingredient
 * POST   /ingredients             – create  (admin only – AdminInterceptor)
 * PUT    /ingredients/{id}        – update  (admin only – AdminInterceptor)
 * DELETE /ingredients/{id}        – delete  (admin only – AdminInterceptor)
 */
@RestController
@RequestMapping("/ingredients")
public class IngredientController {

    private final IngredientService ingredientService;

    public IngredientController(IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    // ── GET /ingredients ──────────────────────────────────────────────────────

    /**
     * List or search ingredients.
     *
     * Query params:
     *   term          – filter by name (substring match)
     *   page          – page number (1-based)
     *   pageSize      – items per page
     *   sortBy        – field name (default "id")
     *   sortDirection – "asc" or "desc" (default "asc")
     *
     * If neither page nor pageSize is provided a plain list is returned.
     */
    @GetMapping
    public ResponseEntity<?> getIngredients(
            @RequestParam(required = false)     String  term,
            @RequestParam(required = false)     Integer page,
            @RequestParam(required = false)     Integer pageSize,
            @RequestParam(defaultValue = "id")  String  sortBy,
            @RequestParam(defaultValue = "asc") String  sortDirection) {

        if (page == null && pageSize == null) {
            // No pagination requested → return a plain list
            List<Ingredient> ingredients = ingredientService.searchIngredients(term);
            return ResponseEntity.ok(ingredients);
        }

        int pageVal     = (page     != null) ? page     : 1;
        int pageSizeVal = (pageSize != null) ? pageSize : 10;

        PageResponse<Ingredient> result =
                ingredientService.searchIngredients(term, pageVal, pageSizeVal,
                        sortBy, sortDirection);
        return ResponseEntity.ok(result);
    }

    // ── GET /ingredients/{id} ─────────────────────────────────────────────────

    /**
     * 200 – ingredient found.
     * 404 – ingredient not found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getIngredient(@PathVariable int id) {
        Optional<Ingredient> ingredient = ingredientService.findIngredient(id);
        if (ingredient.isPresent()) {
            return ResponseEntity.ok(ingredient.get());
        }
        return ResponseEntity.status(404).body("Ingredient not found");
    }

    // ── POST /ingredients ─────────────────────────────────────────────────────

    /**
     * Create a new ingredient.  Admin only (enforced by AdminInterceptor).
     * 201 – ingredient created; body contains saved ingredient with new id.
     */
    @PostMapping
    public ResponseEntity<Ingredient> createIngredient(@RequestBody Ingredient ingredient) {
        ingredientService.saveIngredient(ingredient);
        return ResponseEntity.status(201).body(ingredient);
    }

    // ── PUT /ingredients/{id} ─────────────────────────────────────────────────

    /**
     * Update an existing ingredient.  Admin only.
     * 204 – updated successfully.
     * 404 – ingredient not found.
     */
    @PutMapping("/{id}")
    public ResponseEntity<String> updateIngredient(
            @PathVariable int id,
            @RequestBody  Ingredient updated) {

        if (ingredientService.findIngredient(id).isEmpty()) {
            return ResponseEntity.status(404).body("Ingredient not found");
        }
        updated.setId(id);
        ingredientService.saveIngredient(updated);
        return ResponseEntity.status(204).body("Ingredient updated successfully");
    }

    // ── DELETE /ingredients/{id} ──────────────────────────────────────────────

    /**
     * Delete an ingredient.  Admin only.
     * 204 – deleted.
     * 404 – ingredient not found.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteIngredient(@PathVariable int id) {
        if (ingredientService.findIngredient(id).isEmpty()) {
            return ResponseEntity.status(404).body("Ingredient not found");
        }
        ingredientService.deleteIngredient(id);
        return ResponseEntity.status(204).body("Ingredient deleted successfully");
    }
}
