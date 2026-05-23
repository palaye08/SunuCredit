// src/main/java/com/sunucredit/infrastructure/DemandeCreditRepository.java
package com.sunucredit.infrastructure;

import com.sunucredit.domain.DemandeCredit;
import com.sunucredit.domain.StatutDemande;

import java.util.List;
import java.util.Optional;

/**
 * Interface du repository pour les demandes de crédit.
 *
 * <p>Définit le contrat de persistance indépendamment de l'implémentation
 * (mémoire, base de données, fichier, etc.).</p>
 */
public interface DemandeCreditRepository {

    /**
     * Recherche une demande par son identifiant.
     *
     * @param id identifiant de la demande
     * @return un Optional contenant la demande si trouvée
     */
    Optional<DemandeCredit> findById(String id);

    /**
     * Retourne toutes les demandes de crédit.
     *
     * @return liste de toutes les demandes
     */
    List<DemandeCredit> findAll();

    /**
     * Retourne toutes les demandes ayant un statut donné.
     *
     * @param statut le statut à filtrer
     * @return liste des demandes correspondantes
     */
    List<DemandeCredit> findByStatut(StatutDemande statut);

    /**
     * Persiste une demande de crédit.
     *
     * @param demande la demande à sauvegarder
     */
    void save(DemandeCredit demande);
}
