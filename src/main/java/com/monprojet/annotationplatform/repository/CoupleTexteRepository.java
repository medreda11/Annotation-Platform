package com.monprojet.annotationplatform.repository;

import com.monprojet.annotationplatform.model.CoupleTexte;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CoupleTexteRepository extends JpaRepository<CoupleTexte, Long> {
    Page<CoupleTexte> findByDatasetId(Long datasetId, Pageable pageable);
}