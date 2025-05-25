package com.monprojet.annotationplatform.repository;

import com.monprojet.annotationplatform.model.Dataset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DatasetRepository extends JpaRepository<Dataset, Long> {
    List<Dataset> findAllByEnabled(boolean enabled); // Nouvelle méthode
}