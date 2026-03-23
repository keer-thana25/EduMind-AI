package com.edumindai.repository;

import com.edumindai.model.Summary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SummaryRepository extends JpaRepository<Summary, Long> {
    List<Summary> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<Summary> findByDocumentId(Long documentId);
}
