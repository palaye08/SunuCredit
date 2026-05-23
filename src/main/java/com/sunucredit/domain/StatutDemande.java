// src/main/java/com/sunucredit/domain/StatutDemande.java
package com.sunucredit.domain;

import java.util.Map;
import java.util.Set;

/**
 * Enum représentant le cycle de vie d'une demande de crédit.
 */
public enum StatutDemande {

    NOUVEAU,
    EN_ANALYSE,
    VALIDE,
    REJETE;

    private static final Map<StatutDemande, Set<StatutDemande>> TRANSITIONS = Map.of(
        NOUVEAU,     Set.of(EN_ANALYSE),
        EN_ANALYSE,  Set.of(VALIDE, REJETE),
        VALIDE,      Set.of(),
        REJETE,      Set.of()
    );

    /**
     * Vérifie si une transition vers le statut cible est autorisée.
     *
     * @param cible le statut de destination
     * @return true si la transition est possible, false sinon
     */
    public boolean peutTransitionnerVers(StatutDemande cible) {
        return TRANSITIONS.getOrDefault(this, Set.of()).contains(cible);
    }
}
