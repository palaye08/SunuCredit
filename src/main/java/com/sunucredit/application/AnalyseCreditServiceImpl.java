// src/main/java/com/sunucredit/application/AnalyseCreditServiceImpl.java
package com.sunucredit.application;

import com.sunucredit.domain.DemandeCredit;
import com.sunucredit.domain.StatutDemande;
import com.sunucredit.domain.valueobject.DocumentGarantie;
import com.sunucredit.domain.valueobject.DureeCredit;
import com.sunucredit.domain.valueobject.MontantCredit;
import com.sunucredit.infrastructure.DemandeCreditRepository;
import com.sunucredit.shared.GarantieInsuffisanteException;
import com.sunucredit.shared.SunuCreditException;
import com.sunucredit.shared.TransitionInvalideException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implémentation concrète du service d'analyse de crédit.
 */
public class AnalyseCreditServiceImpl extends AnalyseCreditService {

    private final DemandeCreditRepository repository;

    /**
     * Construit le service avec son repository.
     */
    public AnalyseCreditServiceImpl(DemandeCreditRepository repository) {
        this.repository = repository;
    }

    @Override
    public DemandeCredit soumettreDemandeCredit(
            String idClient, long montantFCFA, int dureeMois, List<String> references) {
        MontantCredit montant = new MontantCredit(montantFCFA);
        DureeCredit duree = new DureeCredit(dureeMois);
        List<DocumentGarantie> garanties = references.stream()
                .map(DocumentGarantie::new)
                .collect(Collectors.toList());
        DemandeCredit demande = new DemandeCredit(idClient, montant, duree, garanties);
        repository.save(demande);
        return demande;
    }

    @Override
    public void instruireEnAnalyse(String idDemande) {
        DemandeCredit demande = repository.findById(idDemande)
                .orElseThrow(() -> new SunuCreditException("Demande introuvable : " + idDemande));
        demande.mettreEnAnalyse();
        repository.save(demande);
    }

    @Override
    public void prendreDecision(String idDemande) {
        DemandeCredit demande = repository.findById(idDemande)
                .orElseThrow(() -> new SunuCreditException("Demande introuvable : " + idDemande));
        try {
            demande.valider();
        } catch (GarantieInsuffisanteException | TransitionInvalideException e) {
            demande.rejeter();
        }
        repository.save(demande);
    }

    @Override
    public List<DemandeCredit> listerDemandesParStatut(StatutDemande statut) {
        return repository.findAll().stream()
                .filter(d -> d.getStatut() == statut)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<DemandeCredit> rechercherParId(String idDemande) {
        return repository.findById(idDemande);
    }
}
