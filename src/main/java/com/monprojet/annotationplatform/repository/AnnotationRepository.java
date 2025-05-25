package com.monprojet.annotationplatform.repository;

import com.monprojet.annotationplatform.model.Annotation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Importer Query
import org.springframework.data.repository.query.Param; // Importer Param
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnotationRepository extends JpaRepository<Annotation, Long> {

    @Query("SELECT a FROM Annotation a JOIN FETCH a.tacheAnnotation t JOIN FETCH t.coupleTexte ct JOIN FETCH t.annotateur u WHERE ct.dataset.id = :datasetId")
    List<Annotation> findByDatasetIdWithDetails(@Param("datasetId") Long datasetId); // Nouvelle méthode
}