package com.revature.service;

import com.revature.dto.PageResponse;
import com.revature.model.Chef;
import com.revature.repository.ChefRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Business logic for Chef operations.
 * Replaces the original ChefService (raw JDBC via ChefDAO).
 */
@Service
@Transactional
public class ChefService {

    private final ChefRepository chefRepository;

    public ChefService(ChefRepository chefRepository) {
        this.chefRepository = chefRepository;
    }

    @Transactional(readOnly = true)
    public Optional<Chef> findChef(int id) {
        return chefRepository.findById(id);
    }

    public void saveChef(Chef chef) {
        Chef saved = chefRepository.save(chef);
        chef.setId(saved.getId());
    }

    @Transactional(readOnly = true)
    public List<Chef> searchChefs(String term) {
        Sort sort = Sort.by("id").ascending();
        if (term == null || term.isBlank()) {
            return chefRepository.findAll(sort);
        }
        return chefRepository.findByUsernameContainingOrEmailContaining(term, term, sort);
    }

    @Transactional(readOnly = true)
    public PageResponse<Chef> searchChefs(String term, int page, int pageSize,
                                          String sortBy, String sortDirection) {
        Sort sort = Sort.by(
                sortDirection.equalsIgnoreCase("desc")
                        ? Sort.Direction.DESC : Sort.Direction.ASC,
                sortBy);
        Pageable pageable = PageRequest.of(page - 1, pageSize, sort);

        if (term == null || term.isBlank()) {
            return PageResponse.from(chefRepository.findAll(pageable));
        }
        return PageResponse.from(
                chefRepository.findByUsernameContainingOrEmailContaining(term, term, pageable));
    }

    public void deleteChef(int id) {
        chefRepository.findById(id).ifPresent(chefRepository::delete);
    }
}
