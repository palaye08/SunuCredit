// src/main/java/com/sunucredit/domain/DemandeCredit.java
package com.sunucredit.domain;

import com.sunucredit.domain.valueobject.DocumentGarantie;
import com.sunucredit.domain.valueobject.DureeCredit;
import com.sunucredit.domain.valueobject.MontantCredit;
import com.sunucredit.shared.GarantieInsuffisanteException;
import com.sunucredit.shared.TransitionInvalideException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Entité riche représentant une demande de crédit.
 * Cœur du domaine métier.
 */
public class DemandeCredit {

    private final String idDemande;
    private final String idClient;
    private final MontantCredit montant;
    private final DureeCredit duree;
    private final List<DocumentGarantie> garanties;
    private StatutDemande statut;

    /**
     * Construit une nouvelle demande de crédit.
     */
    public DemandeCredit(String idClient, MontantCredit montant, DureeCredit duree,
                         List<DocumentGarantie> garanties) {
        Objects.requireNonNull(idClient, "L'identifiant client ne peut pas être null");
        if (idClient.isBlank()) {
            throw new IllegalArgumentException("L'identifiant client ne peut pas être vide");
        }
        this.idDemande = UUID.randomUUID().toString();
        this.idClient = idClient;
        this.montant = Objects.requireNonNull(montant, "Le montant ne peut pas être null");
        this.duree = Objects.requireNonNull(duree, "La durée ne peut pas être null");
        this.garanties = new ArrayList<>(Objects.requireNonNull(garanties, "La liste des garanties ne peut pas être null"));
        this.statut = StatutDemande.NOUVEAU;
    }

    /**
     * Passe la demande en analyse.
     */
    public void mettreEnAnalyse() {
        if (!this.statut.peutTransitionnerVers(StatutDemande.EN_ANALYSE)) {
            throw new TransitionInvalideException("Impossible : " + statut + " → EN_ANALYSE");
        }
        this.statut = StatutDemande.EN_ANALYSE;
    }

    /**
     * Valide la demande de crédit.
     */
    public void valider() {
        if (!this.statut.peutTransitionnerVers(StatutDemande.VALIDE)) {
            throw new TransitionInvalideException("Impossible : " + statut + " → VALIDE");
        }
        if (!aAssezDeGaranties()) {
            throw new GarantieInsuffisanteException(
                "Minimum 2 garanties requises, " + garanties.size() + " fournie(s)"
            );
        }
        if (calculerMontantTotal().getValeurFCFA() > 5_000_000) {
            throw new TransitionInvalideException("Montant total dépasse le plafond de 5 000 000 FCFA");
        }
        this.statut = StatutDemande.VALIDE;
    }

    /**
     * Rejette la demande de crédit.
     */
    public void rejeter() {
        if (!this.statut.peutTransitionnerVers(StatutDemande.REJETE)) {
            throw new TransitionInvalideException("Impossible : " + statut + " → REJETE");
        }
        this.statut = StatutDemande.REJETE;
    }

    public boolean aAssezDeGaranties() {
        return this.garanties.size() >= 2;
    }

    public MontantCredit calculerMontantTotal() {
        return montant.ajouterMontant(montant.calculerFraisDossier());
    }

    public String getIdDemande() {
        return idDemande;
    }

    public String getIdClient() {
        return idClient;
    }

    public MontantCredit getMontant() {
        return montant;
    }

    public DureeCredit getDuree() {
        return duree;
    }

    public List<DocumentGarantie> getGaranties() {
        return Collections.unmodifiableList(this.garanties);
    }

    public StatutDemande getStatut() {
        return statut;
    }

    @Override
    public String toString() {
        return "DemandeCredit{" +
                "idDemande='" + idDemande + '\'' +
                ", idClient='" + idClient + '\'' +
                ", montant=" + montant +
                ", duree=" + duree +
                ", statut=" + statut +
                '}';
    }
}
