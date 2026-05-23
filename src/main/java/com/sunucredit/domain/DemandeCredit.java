// src/main/java/com/sunucredit/domain/DemandeCredit.java
package com.sunucredit.domain;

import com.sunucredit.domain.valueobject.DocumentGarantie;
import com.sunucredit.domain.valueobject.DureeCredit;
import com.sunucredit.domain.valueobject.MontantCredit;
import com.sunucredit.shared.GarantieInsuffisanteException;
import com.sunucredit.shared.MontantInvalideException;
import com.sunucredit.shared.TransitionInvalideException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Entité riche représentant une demande de crédit.
 * Cœur du domaine métier — encapsule toute la logique liée à une demande.
 *
 * <p>Tous les champs sont finaux sauf {@code statut}, qui évolue selon
 * le cycle de vie défini par {@link StatutDemande}.</p>
 *
 * <p><strong>Aucun setter n'est exposé.</strong> Les mutations se font
 * exclusivement via les méthodes métier ({@code mettreEnAnalyse()},
 * {@code valider()}, {@code rejeter()}).</p>
 */
public class DemandeCredit {

    private static final int GARANTIES_MINIMUM = 2;
    private static final long MONTANT_TOTAL_MAX = 5_000_000L;

    private final String idDemande;
    private final String idClient;
    private final MontantCredit montant;
    private final DureeCredit duree;
    private final List<DocumentGarantie> garanties;
    private StatutDemande statut;

    /**
     * Construit une nouvelle demande de crédit.
     *
     * @param idClient   identifiant du client (non null, non vide)
     * @param montant    montant du crédit demandé
     * @param duree      durée du crédit
     * @param garanties  liste des documents de garantie
     * @throws NullPointerException     si un paramètre obligatoire est null
     * @throws IllegalArgumentException si idClient est vide
     */
    public DemandeCredit(String idClient, MontantCredit montant, DureeCredit duree,
                         List<DocumentGarantie> garanties) {
        Objects.requireNonNull(idClient, "L'identifiant client ne peut pas être null");
        if (idClient.isBlank()) {
            throw new IllegalArgumentException("L'identifiant client ne peut pas être vide");
        }
        Objects.requireNonNull(montant, "Le montant ne peut pas être null");
        Objects.requireNonNull(duree, "La durée ne peut pas être null");
        Objects.requireNonNull(garanties, "La liste des garanties ne peut pas être null");

        this.idDemande = UUID.randomUUID().toString();
        this.idClient = idClient;
        this.montant = montant;
        this.duree = duree;
        this.garanties = new ArrayList<>(garanties); // copie défensive
        this.statut = StatutDemande.NOUVEAU;
    }

    // ═══════════════════════════════════════════════════════
    // MÉTHODES MÉTIER — Transitions d'état
    // ═══════════════════════════════════════════════════════

    /**
     * Passe la demande en analyse.
     * Transition autorisée : NOUVEAU → EN_ANALYSE uniquement.
     *
     * @throws TransitionInvalideException si la transition n'est pas autorisée
     */
    public void mettreEnAnalyse() {
        verifierTransition(StatutDemande.EN_ANALYSE);
        this.statut = StatutDemande.EN_ANALYSE;
    }

    /**
     * Valide la demande de crédit.
     * Transition autorisée : EN_ANALYSE → VALIDE uniquement.
     *
     * <p>Vérifie en plus :</p>
     * <ul>
     *   <li>Que le nombre de garanties est suffisant (≥ 2)</li>
     *   <li>Que le montant total (montant + frais) ne dépasse pas 5 000 000 FCFA</li>
     * </ul>
     *
     * @throws TransitionInvalideException    si la transition n'est pas autorisée
     *                                        ou si le montant total dépasse le plafond
     * @throws GarantieInsuffisanteException  si le nombre de garanties est insuffisant
     */
    public void valider() {
        verifierTransition(StatutDemande.VALIDE);

        if (!aAssezDeGaranties()) {
            throw new GarantieInsuffisanteException(
                    "La demande nécessite au moins " + GARANTIES_MINIMUM
                            + " documents de garantie. Fournis : " + garanties.size());
        }

        MontantCredit montantTotal = calculerMontantTotal();
        if (montantTotal.getValeurFCFA() > MONTANT_TOTAL_MAX) {
            throw new TransitionInvalideException(
                    "Le montant total (" + montantTotal + ") dépasse le plafond autorisé de "
                            + MONTANT_TOTAL_MAX + " FCFA");
        }

        this.statut = StatutDemande.VALIDE;
    }

    /**
     * Rejette la demande de crédit.
     * Transition autorisée : EN_ANALYSE → REJETE uniquement.
     *
     * @throws TransitionInvalideException si la transition n'est pas autorisée
     */
    public void rejeter() {
        verifierTransition(StatutDemande.REJETE);
        this.statut = StatutDemande.REJETE;
    }

    // ═══════════════════════════════════════════════════════
    // MÉTHODES MÉTIER — Logique de calcul
    // ═══════════════════════════════════════════════════════

    /**
     * Vérifie si la demande possède assez de documents de garantie.
     *
     * @return {@code true} si le nombre de garanties est ≥ 2
     */
    public boolean aAssezDeGaranties() {
        return garanties.size() >= GARANTIES_MINIMUM;
    }

    /**
     * Calcule le montant total de la demande (montant + frais de dossier à 2%).
     *
     * @return le montant total sous forme de {@link MontantCredit}
     */
    public MontantCredit calculerMontantTotal() {
        return montant.ajouterMontant(montant.calculerFraisDossier());
    }

    // ═══════════════════════════════════════════════════════
    // GETTERS — Aucun setter
    // ═══════════════════════════════════════════════════════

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

    /**
     * Retourne une vue non modifiable de la liste des garanties.
     * Protection contre la fuite d'abstraction.
     *
     * @return liste non modifiable des documents de garantie
     */
    public List<DocumentGarantie> getGaranties() {
        return Collections.unmodifiableList(garanties);
    }

    public StatutDemande getStatut() {
        return statut;
    }

    // ═══════════════════════════════════════════════════════
    // MÉTHODES PRIVÉES
    // ═══════════════════════════════════════════════════════

    /**
     * Vérifie qu'une transition vers le statut cible est autorisée.
     *
     * @param cible le statut de destination
     * @throws TransitionInvalideException si la transition est interdite
     */
    private void verifierTransition(StatutDemande cible) {
        if (!this.statut.peutTransitionnerVers(cible)) {
            throw new TransitionInvalideException(
                    "Transition interdite : " + this.statut + " → " + cible);
        }
    }

    @Override
    public String toString() {
        return "DemandeCredit{" +
                "id='" + idDemande + '\'' +
                ", client='" + idClient + '\'' +
                ", montant=" + montant +
                ", duree=" + duree +
                ", statut=" + statut +
                ", garanties=" + garanties.size() +
                '}';
    }
}
