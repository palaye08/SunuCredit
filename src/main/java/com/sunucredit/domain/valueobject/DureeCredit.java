// src/main/java/com/sunucredit/domain/valueobject/DureeCredit.java
package com.sunucredit.domain.valueobject;

import com.sunucredit.shared.DureeInvalideException;

/**
 * Value Object représentant la durée d'un crédit en mois.
 * Immutable — aucun setter.
 */
public final class DureeCredit {

    private final int mois;

    /**
     * Construit une DureeCredit avec validation de l'invariant.
     *
     * @param mois durée en mois
     * @throws DureeInvalideException si la durée est hors bornes
     */
    public DureeCredit(int mois) {
        if (mois < 3 || mois > 60) {
            throw new DureeInvalideException("Durée " + mois + " mois hors plage [3 – 60]");
        }
        this.mois = mois;
    }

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
