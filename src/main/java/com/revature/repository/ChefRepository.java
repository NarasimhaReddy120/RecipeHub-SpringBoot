package com.revature.repository;

import com.revature.model.Chef;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Chef entities.
 * Replaces the hand-written JDBC in the original ChefDAO.
 *
 * Spring generates implementations for all methods automatically.
 */
@Repository
public interface ChefRepository extends JpaRepository<Chef, Integer> {

    /** Find by username OR email containing a term (non-paginated). */
    List<Chef> findByUsernameContainingOrEmailContaining(
            String username, String email, Sort sort);

    /** Paginated version of the above. */
    Page<Chef> findByUsernameContainingOrEmailContaining(
            String username, String email, Pageable pageable);

    /** Exact username lookup – used for login and duplicate-check on register. */
    Optional<Chef> findByUsername(String username);
}
