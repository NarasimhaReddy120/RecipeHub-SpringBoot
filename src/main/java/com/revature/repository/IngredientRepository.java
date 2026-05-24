package com.revature.repository;

import com.revature.model.Ingredient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for Ingredient entities.
 * Replaces the hand-written JDBC in the original IngredientDAO.
 */
@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Integer> {

    /** Search by name containing a term (non-paginated). */
    List<Ingredient> findByNameContaining(String name, Sort sort);

    /** Paginated version. */
    Page<Ingredient> findByNameContaining(String name, Pageable pageable);
}
