// src/main/java/com/sunucredit/application/AnalyseCreditServiceImpl.java
package com.sunucredit.application;

import com.sunucredit.domain.DemandeCredit;
import com.sunucredit.domain.StatutDemande;

import java.util.List;
import java.util.Optional;

/**
 * Implémentation concrète du service d'analyse de crédit.
 *
 * <p>Les corps des méthodes sont à implémenter en Partie 2.</p>
 */
public class AnalyseCreditServiceImpl extends AnalyseCreditService {

    @Override
    public DemandeCredit soumettreDemandeCredit(
            String idClient, long montantFCFA, int dureeMois, List<String> references) {
        throw new UnsupportedOperationException("TODO - Partie 2");
    }

    @Override
    public void instruireEnAnalyse(String idDemande) {
        throw new UnsupportedOperationException("TODO - Partie 2");
    }

    @Override
    public void prendreDecision(String idDemande) {
        throw new UnsupportedOperationException("TODO - Partie 2");
    }

    @Override
    public List<DemandeCredit> listerDemandesParStatut(StatutDemande statut) {
        throw new UnsupportedOperationException("TODO - Partie 2");
    }

    @Override
    public Optional<DemandeCredit> rechercherParId(String idDemande) {
        throw new UnsupportedOperationException("TODO - Partie 2");
    }
}
