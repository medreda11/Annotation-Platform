package com.monprojet.annotationplatform.repository;

import com.monprojet.annotationplatform.model.TacheAnnotation;
import com.monprojet.annotationplatform.model.Utilisateur;
import com.monprojet.annotationplatform.model.CoupleTexte;
import com.monprojet.annotationplatform.model.Dataset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TacheAnnotationRepository extends JpaRepository<TacheAnnotation, Long> {

    boolean existsByAnnotateurAndCoupleTexte(Utilisateur annotateur, CoupleTexte coupleTexte);
    List<TacheAnnotation> findByCoupleTexte_Dataset(Dataset dataset);
    @Query("SELECT DISTINCT t.annotateur FROM TacheAnnotation t WHERE t.coupleTexte.dataset = :dataset")
    List<Utilisateur> findDistinctAnnotateursByDataset(@org.springframework.data.repository.query.Param("dataset") Dataset dataset);

    List<TacheAnnotation> findByAnnotateur(Utilisateur annotateur);
    List<TacheAnnotation> findByAnnotateurAndStatut(Utilisateur annotateur, String statut);
    List<TacheAnnotation> findByAnnotateurAndCoupleTexte_DatasetAndStatut(Utilisateur annotateur, Dataset dataset, String statut);
    List<TacheAnnotation> findByStatut(String statut);

    long countByCoupleTexte_Dataset(Dataset dataset);
    long countByCoupleTexte_DatasetAndStatut(Dataset dataset, String statut); 

}