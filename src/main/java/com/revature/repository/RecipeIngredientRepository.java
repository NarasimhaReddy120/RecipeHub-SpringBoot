package com.revature.repository;

import com.revature.model.RecipeIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for RecipeIngredient (join-table) entities.
 * Basic CRUD is inherited from JpaRepository.
 * Cascade from Recipe handles deletion automatically.
 */
@Repository
public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredient, Integer> {
}
