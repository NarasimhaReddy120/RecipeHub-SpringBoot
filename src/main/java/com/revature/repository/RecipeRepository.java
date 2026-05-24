package com.revature.repository;

import com.revature.model.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for Recipe entities.
 * Replaces the hand-written JDBC in the original RecipeDAO.
 *
 * Note: the original searchRecipesByTerm(term, pageOptions) searched only by
 * name in the paginated variant but searched name+instructions in the
 * non-paginated variant – an inconsistency.  Both variants here search
 * name OR instructions uniformly.
 */
@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Integer> {

    /** Search name OR instructions (non-paginated). */
    List<Recipe> findByNameContainingOrInstructionsContaining(
            String name, String instructions, Sort sort);

    /** Paginated version. */
    Page<Recipe> findByNameContainingOrInstructionsContaining(
            String name, String instructions, Pageable pageable);
}
