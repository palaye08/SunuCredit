// src/main/java/com/sunucredit/application/AnalyseCreditService.java
package com.sunucredit.application;

import com.sunucredit.domain.DemandeCredit;
import com.sunucredit.domain.StatutDemande;

import java.util.List;
import java.util.Optional;

/**
 * Service applicatif abstrait pour l'analyse des demandes de crédit.
 *
 * <p>Ce service ne contient que de l'<strong>orchestration</strong> :
 * récupérer les données, appeler les méthodes métier de l'entité,
 * et persister les résultats. Il ne manipule JAMAIS directement
 * les données internes des entités du domaine.</p>
 */
public abstract class AnalyseCreditService {

    /**
     * Soumet une nouvelle demande de crédit.
     *
     * @param idClient    identifiant du client
     * @param montantFCFA montant demandé en Francs CFA
     * @param dureeMois   durée du crédit en mois
     * @param references  liste des références de documents de garantie
     * @return la demande de crédit créée avec le statut NOUVEAU
     */
    public abstract DemandeCredit soumettreDemandeCredit(
            String idClient, long montantFCFA, int dureeMois, List<String> references);

    /**
     * Passe une demande en analyse.
     *
     * @param idDemande identifiant de la demande
     */
    public abstract void instruireEnAnalyse(String idDemande);

    /**
     * Prend une décision sur une demande en analyse (validation ou rejet).
     *
     * @param idDemande identifiant de la demande
     */
    public abstract void prendreDecision(String idDemande);

    /**
     * Liste toutes les demandes ayant un statut donné.
     *
     * @param statut le statut à filtrer
     * @return liste des demandes correspondantes
     */
    public abstract List<DemandeCredit> listerDemandesParStatut(StatutDemande statut);

    /**
     * Recherche une demande par son identifiant.
     *
     * @param idDemande identifiant de la demande
     * @return un Optional contenant la demande si trouvée, vide sinon
     */
    public abstract Optional<DemandeCredit> rechercherParId(String idDemande);
}
