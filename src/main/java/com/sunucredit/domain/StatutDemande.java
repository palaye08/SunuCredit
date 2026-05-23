// src/main/java/com/sunucredit/domain/StatutDemande.java
package com.sunucredit.domain;

/**
 * Enum représentant le cycle de vie d'une demande de crédit.
 *
 * <p>Transitions autorisées :</p>
 * <ul>
 *   <li>{@code NOUVEAU} → {@code EN_ANALYSE} uniquement</li>
 *   <li>{@code EN_ANALYSE} → {@code VALIDE} ou {@code REJETE}</li>
 *   <li>{@code VALIDE} → aucune (état final)</li>
 *   <li>{@code REJETE} → aucune (état final)</li>
 * </ul>
 */
public enum StatutDemande {

    NOUVEAU,
    EN_ANALYSE,
    VALIDE,
    REJETE;

    /**
     * Vérifie si une transition vers le statut cible est autorisée
     * depuis le statut courant.
     *
     * @param cible le statut de destination
     * @return {@code true} si la transition est valide, {@code false} sinon
     */
    public boolean peutTransitionnerVers(StatutDemande cible) {
        return switch (this) {
            case NOUVEAU    -> cible == EN_ANALYSE;
            case EN_ANALYSE -> cible == VALIDE || cible == REJETE;
            case VALIDE     -> false;
            case REJETE     -> false;
        };
    }
}
