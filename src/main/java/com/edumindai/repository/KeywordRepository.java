package com.edumindai.repository;

import com.edumindai.model.Keyword;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KeywordRepository extends JpaRepository<Keyword, Long> {
    List<Keyword> findByUserId(Long userId);
    List<Keyword> findByDocumentId(Long documentId);
}
