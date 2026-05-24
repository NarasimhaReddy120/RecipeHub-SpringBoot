package com.revature;

import com.revature.model.Chef;
import com.revature.model.Ingredient;
import com.revature.model.Recipe;
import com.revature.repository.ChefRepository;
import com.revature.repository.IngredientRepository;
import com.revature.repository.RecipeRepository;
import com.revature.service.AuthenticationService;
import com.revature.service.RecipeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests that run against an in-memory H2 database
 * (see src/test/resources/application.properties).
 * No MySQL installation is required to run these tests.
 */
@SpringBootTest
@ActiveProfiles("test")
class RecipeHubApplicationTests {

    @Autowired
    private ChefRepository chefRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private AuthenticationService authService;

    @Autowired
    private RecipeService recipeService;

    // ── Context loads ─────────────────────────────────────────────────────────

    @Test
    void contextLoads() {
        // Verifies that the Spring application context starts correctly.
        assertNotNull(chefRepository);
        assertNotNull(recipeRepository);
        assertNotNull(ingredientRepository);
    }

    // ── Chef / Auth ───────────────────────────────────────────────────────────

    @Test
    void registerAndLogin_happyPath() {
        Chef chef = new Chef("testChef", "test@example.com", "secret", false);
        Chef saved = authService.registerChef(chef);

        assertNotNull(saved);
        assertTrue(saved.getId() > 0, "Saved chef should have a generated id");

        String token = authService.login(new Chef("testChef", "secret"));
        assertNotNull(token, "Login should return a token for valid credentials");

        Chef fromToken = authService.getChefFromSessionToken(token);
        assertNotNull(fromToken);
        assertEquals("testChef", fromToken.getUsername());

        authService.logout(token);
        assertNull(authService.getChefFromSessionToken(token),
                "Token should be invalid after logout");
    }

    @Test
    void register_duplicateUsername_returnsNull() {
        authService.registerChef(new Chef("dupUser", "dup@test.com", "pw", false));
        Chef duplicate = authService.registerChef(new Chef("dupUser", "other@test.com", "pw2", false));
        assertNull(duplicate, "Registering a duplicate username should return null");
    }

    @Test
    void login_wrongPassword_returnsNull() {
        authService.registerChef(new Chef("loginUser", "login@test.com", "correct", false));
        String token = authService.login(new Chef("loginUser", "wrong"));
        assertNull(token, "Login with wrong password should return null");
    }

    // ── Recipe ────────────────────────────────────────────────────────────────

    @Test
    void createAndFindRecipe() {
        Chef author = chefRepository.save(
                new Chef("recipeAuthor", "ra@test.com", "pw", false));

        Recipe recipe = new Recipe("Test Soup", "Boil water. Add things.");
        recipe.setAuthor(author);
        recipeService.saveRecipe(recipe);

        assertTrue(recipe.getId() > 0, "Saved recipe should have a generated id");

        Optional<Recipe> found = recipeService.findRecipe(recipe.getId());
        assertTrue(found.isPresent());
        assertEquals("Test Soup", found.get().getName());
    }

    @Test
    void deleteRecipe_removesFromDb() {
        Chef author = chefRepository.save(
                new Chef("delAuthor", "del@test.com", "pw", false));
        Recipe recipe = new Recipe("Delete Me", "Instructions.");
        recipe.setAuthor(author);
        recipeService.saveRecipe(recipe);

        int id = recipe.getId();
        recipeService.deleteRecipe(id);

        assertFalse(recipeService.findRecipe(id).isPresent(),
                "Deleted recipe should not be found");
    }

    // ── Ingredient ────────────────────────────────────────────────────────────

    @Test
    void saveAndFindIngredient() {
        Ingredient ing = new Ingredient("testingredient");
        ingredientRepository.save(ing);

        assertTrue(ing.getId() > 0);
        Optional<Ingredient> found = ingredientRepository.findById(ing.getId());
        assertTrue(found.isPresent());
        assertEquals("testingredient", found.get().getName());
    }

    // ── Search ────────────────────────────────────────────────────────────────

    @Test
    void searchRecipesByName_returnsMatches() {
        Chef author = chefRepository.save(
                new Chef("searchAuthor", "sa@test.com", "pw", false));

        Recipe r1 = new Recipe("Carrot Bisque", "Blend carrots.");
        r1.setAuthor(author);
        Recipe r2 = new Recipe("Potato Stew", "Simmer potatoes.");
        r2.setAuthor(author);
        recipeService.saveRecipe(r1);
        recipeService.saveRecipe(r2);

        var results = recipeService.searchRecipes("Carrot");
        assertTrue(results.stream().anyMatch(r -> r.getName().contains("Carrot")));
        assertTrue(results.stream().noneMatch(r -> r.getName().contains("Potato")));
    }
}
