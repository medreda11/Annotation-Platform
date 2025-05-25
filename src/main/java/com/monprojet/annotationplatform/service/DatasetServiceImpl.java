package com.monprojet.annotationplatform.service;

// ... autres imports ...
import com.monprojet.annotationplatform.model.Dataset;
import com.monprojet.annotationplatform.model.CoupleTexte;
import com.monprojet.annotationplatform.repository.DatasetRepository;
import com.monprojet.annotationplatform.repository.CoupleTexteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

// ... autres java.io, etc. ...
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional // Transactionnel par défaut pour les méthodes qui modifient des données
public class DatasetServiceImpl implements DatasetService {

    private final DatasetRepository datasetRepository;
    private final CoupleTexteRepository coupleTexteRepository;

    public DatasetServiceImpl(DatasetRepository datasetRepository, CoupleTexteRepository coupleTexteRepository) {
        this.datasetRepository = datasetRepository;
        this.coupleTexteRepository = coupleTexteRepository;
    }

    // --- ADMIN Methods ---

    @Override
    public Dataset createDataset(String nomDataset, String description, String classes, MultipartFile file) throws IOException, IllegalArgumentException {
        // ... (code existant) ...
        if (nomDataset == null || nomDataset.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom du dataset est obligatoire.");
        }
        if (classes == null || classes.trim().isEmpty() || !classes.contains(";")) {
            throw new IllegalArgumentException("Les classes doivent être spécifiées et séparées par des points-virgules (;).");
        }
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Le fichier du dataset est obligatoire.");
        }

        Dataset dataset = new Dataset();
        dataset.setNomDataset(nomDataset.trim());
        dataset.setDescription(description != null ? description.trim() : null);
        dataset.setClasses(classes.trim());
        dataset.setEnabled(true); // S'assurer qu'il est actif lors de la création

        // ... (lecture et traitement du fichier, ajout des couples) ...
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                String[] parts = line.split(",", 3);
                if (parts.length >= 3) {
                    String text1 = parts[1].trim();
                    String text2 = parts[2].trim();
                    CoupleTexte couple = new CoupleTexte(text1, text2);
                    dataset.addCouple(couple);
                } else {
                    System.err.println("Ligne ignorée car mal formattée : " + line);
                }
            }
        } catch (IOException e) {
            throw new IOException("Erreur lors de la lecture du fichier du dataset: " + e.getMessage(), e);
        }

        return datasetRepository.save(dataset);
    }

    //Récupère seulement les datasets ACTIFS par défaut ---
    @Override
    @Transactional(readOnly = true)
    public List<Dataset> getAllEnabledDatasets() { // Renommer cette méthode si tu veux garder l'ancienne qui retourne tout
        // Ou simplement modifier celle-ci pour ne retourner que les actifs
        return datasetRepository.findAllByEnabled(true); // Utilise la nouvelle méthode du repository
    }

    @Override
    @Transactional(readOnly = true)
    public Dataset getDatasetById(Long id) {
        return datasetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dataset non trouvé avec l'ID: " + id));
    }

    //(Dé)activer un dataset ---
    @Override
    public Dataset toggleDatasetStatus(Long id) throws IllegalArgumentException {
        Dataset dataset = datasetRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dataset non trouvé avec l'ID: " + id));

        // Changer le statut 'enabled'
        dataset.setEnabled(!dataset.isEnabled());

        // Sauvegarder le dataset (la transaction le fera automatiquement)
        return datasetRepository.save(dataset);
    }

    // Optionnel: ajouter une méthode pour lister TOUS les datasets (actifs et inactifs)
    @Transactional(readOnly = true)
    public List<Dataset> getAllDatasetsIncludingDisabled() {
        return datasetRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CoupleTexte> getDatasetCouplesWithPagination(Long datasetId, Pageable pageable) {
        return coupleTexteRepository.findByDatasetId(datasetId, pageable);
    }

}