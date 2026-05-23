// src/main/java/com/sunucredit/domain/valueobject/DureeCredit.java
package com.sunucredit.domain.valueobject;

import com.sunucredit.shared.DureeInvalideException;

import java.util.Objects;

/**
 * Value Object représentant la durée d'un crédit en mois.
 * Immutable — aucun setter.
 *
 * <p>Invariant : la durée doit être strictement comprise entre 3 et 60 mois.</p>
 */
public final class DureeCredit {

    private static final int DUREE_MIN = 3;
    private static final int DUREE_MAX = 60;

    private final int mois;

    /**
     * Construit une DureeCredit avec validation de l'invariant.
     *
     * @param mois durée en mois
     * @throws DureeInvalideException si la durée est hors bornes
     */
    public DureeCredit(int mois) {
        if (mois < DUREE_MIN || mois > DUREE_MAX) {
            throw new DureeInvalideException(
                    "La durée doit être comprise entre " + DUREE_MIN + " et " + DUREE_MAX
                            + " mois. Reçu : " + mois + " mois");
        }
        this.mois = mois;
    }

    /**
     * Retourne la durée en mois.
     */
    public int getMois() {
        return mois;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DureeCredit that)) return false;
        return mois == that.mois;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(mois);
    }

    @Override
    public String toString() {
        return mois + " mois";
    }
}
