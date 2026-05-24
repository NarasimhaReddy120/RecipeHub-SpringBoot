package com.revature.service;

import com.revature.dto.PageResponse;
import com.revature.model.Ingredient;
import com.revature.repository.IngredientRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for Ingredient operations.
 * Replaces the original IngredientService (raw JDBC via IngredientDAO).
 */
@Service
@Transactional
public class IngredientService {

    private final IngredientRepository ingredientRepository;

    public IngredientService(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Ingredient> findIngredient(int id) {
        return ingredientRepository.findById(id);
    }

    public void saveIngredient(Ingredient ingredient) {
        Ingredient saved = ingredientRepository.save(ingredient);
        ingredient.setId(saved.getId());
    }

    public void deleteIngredient(int id) {
        ingredientRepository.findById(id).ifPresent(ingredientRepository::delete);
    }

    @Transactional(readOnly = true)
    public List<Ingredient> searchIngredients(String term) {
        Sort sort = Sort.by("id").ascending();
        if (term == null || term.isBlank()) {
            return ingredientRepository.findAll(sort);
        }
        return ingredientRepository.findByNameContaining(term, sort);
    }

    @Transactional(readOnly = true)
    public PageResponse<Ingredient> searchIngredients(String term, int page, int pageSize,
                                                       String sortBy, String sortDirection) {
        Sort sort = Sort.by(
                sortDirection.equalsIgnoreCase("desc")
                        ? Sort.Direction.DESC : Sort.Direction.ASC,
                sortBy);
        Pageable pageable = PageRequest.of(page - 1, pageSize, sort);

        if (term == null || term.isBlank()) {
            return PageResponse.from(ingredientRepository.findAll(pageable));
        }
        return PageResponse.from(ingredientRepository.findByNameContaining(term, pageable));
    }
}
