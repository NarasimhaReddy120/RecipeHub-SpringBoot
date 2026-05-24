package com.revature.service;

import com.revature.dto.PageResponse;
import com.revature.model.Chef;
import com.revature.model.Recipe;
import com.revature.model.RecipeIngredient;
import com.revature.repository.ChefRepository;
import com.revature.repository.IngredientRepository;
import com.revature.repository.RecipeRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for Recipe operations.
 *
 * Bug fixes vs. original:
 *   1. saveRecipe: the original did ps.setInt(chef_id, null) → NPE.
 *      Here, the managed Chef is always resolved from the DB before save.
 *   2. saveRecipe: each RecipeIngredient's ingredient was a detached entity
 *      (plain JSON-deserialized object, not in the JPA session). JPA would
 *      throw "detached entity passed to persist". We now replace each
 *      ingredient with a managed proxy via getReferenceById().
 *   3. searchRecipes (paginated) now searches name OR instructions to match
 *      the non-paginated variant.
 *   4. @Transactional added on all multi-step DB operations.
 */
@Service
@Transactional
public class RecipeService {

    private final RecipeRepository     recipeRepository;
    private final ChefRepository       chefRepository;
    private final IngredientRepository ingredientRepository;  // FIX: needed to resolve detached Ingredient entities

    public RecipeService(RecipeRepository recipeRepository,
                         ChefRepository chefRepository,
                         IngredientRepository ingredientRepository) {
        this.recipeRepository     = recipeRepository;
        this.chefRepository       = chefRepository;
        this.ingredientRepository = ingredientRepository;
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Optional<Recipe> findRecipe(int id) {
        return recipeRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Recipe> searchRecipes(String term) {
        Sort sort = Sort.by("id").ascending();
        if (term == null || term.isBlank()) {
            return recipeRepository.findAll(sort);
        }
        return recipeRepository
                .findByNameContainingOrInstructionsContaining(term, term, sort);
    }

    @Transactional(readOnly = true)
    public PageResponse<Recipe> searchRecipes(String term, int page, int pageSize,
                                              String sortBy, String sortDirection) {
        Sort sort = Sort.by(
                sortDirection.equalsIgnoreCase("desc")
                        ? Sort.Direction.DESC : Sort.Direction.ASC,
                sortBy);
        Pageable pageable = PageRequest.of(page - 1, pageSize, sort);

        if (term == null || term.isBlank()) {
            return PageResponse.from(recipeRepository.findAll(pageable));
        }
        return PageResponse.from(
                recipeRepository.findByNameContainingOrInstructionsContaining(
                        term, term, pageable));
    }

    // ── Write ─────────────────────────────────────────────────────────────────

    /**
     * Create or update a recipe.
     *
     * FIX 1 – Author resolution:
     *   If the request body carries only {"id": N} for author, we load the
     *   managed Chef by that id.  This prevents "detached entity" errors and
     *   was the original source of the NPE bug.
     *
     * FIX 2 – Ingredient resolution:
     *   Each RecipeIngredient.ingredient coming from the request body is a
     *   plain, non-managed object (Jackson-deserialized).  Passing it to
     *   recipeRepository.save() causes Hibernate to throw:
     *     "detached entity passed to persist: Ingredient"
     *   We replace each ingredient with a managed proxy via getReferenceById().
     *   We also ensure the back-reference (RecipeIngredient.recipe) is set
     *   so the FK column is populated correctly.
     */
    public void saveRecipe(Recipe recipe) {

        // ── Resolve managed Chef ────────────────────────────────────────────
        if (recipe.getAuthor() != null && recipe.getAuthor().getId() != 0) {
            Chef managedAuthor = chefRepository
                    .findById(recipe.getAuthor().getId())
                    .orElse(null);
            recipe.setAuthor(managedAuthor);
        }

        // ── Resolve managed Ingredients in each RecipeIngredient ────────────
        if (recipe.getIngredients() != null) {
            for (RecipeIngredient ri : recipe.getIngredients()) {

                // Ensure FK back-reference is always set
                ri.setRecipe(recipe);

                // Replace detached Ingredient with a managed JPA proxy
                if (ri.getIngredient() != null && ri.getIngredient().getId() != 0) {
                    ri.setIngredient(
                            ingredientRepository.getReferenceById(
                                    ri.getIngredient().getId()));
                }
            }
        }

        Recipe saved = recipeRepository.save(recipe);
        recipe.setId(saved.getId());
    }

    /**
     * Delete a recipe by id.
     * CascadeType.ALL + orphanRemoval on Recipe.ingredients automatically
     * removes all RecipeIngredient rows first, so no manual join-table deletion
     * is needed (unlike the original raw-JDBC version).
     */
    public void deleteRecipe(int id) {
        recipeRepository.findById(id).ifPresent(recipeRepository::delete);
    }
}
