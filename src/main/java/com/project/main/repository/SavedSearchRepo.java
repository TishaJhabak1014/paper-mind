package com.project.main.repository;

import com.project.main.entity.SavedSearch;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedSearchRepo extends JpaRepository<SavedSearch, Long> {
    List<SavedSearch> findTop100ByAccount_IdOrderByCreatedAtDesc(Long accountId);
    Optional<SavedSearch> findByIdAndAccount_Id(Long id, Long accountId);
    void deleteByIdAndAccount_Id(Long id, Long accountId);
}
