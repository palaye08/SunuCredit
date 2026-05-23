// src/main/java/com/sunucredit/domain/valueobject/MontantCredit.java
package com.sunucredit.domain.valueobject;

import com.sunucredit.shared.MontantInvalideException;
import java.util.Objects;

/**
 * Value Object représentant un montant de crédit en Francs CFA.
 * Immutable — aucun setter.
 */
public final class MontantCredit {

    private final long valeurFCFA;

    /**
     * Constructeur privé interne permettant de contourner les validations pour les calculs.
     */
    private MontantCredit(long valeur, boolean interne) {
        this.valeurFCFA = valeur;
    }

    /**
     * Constructeur public avec validation de l'invariant.
     *
     * @param valeurFCFA montant en Francs CFA
     * @throws MontantInvalideException si le montant est hors bornes
     */
    public MontantCredit(long valeurFCFA) {
        if (valeurFCFA < 50_000 || valeurFCFA > 5_000_000) {
            throw new MontantInvalideException(
                "Montant " + valeurFCFA + " FCFA hors plage [50 000 – 5 000 000]"
            );
        }
        this.valeurFCFA = valeurFCFA;
    }

    public long getValeurFCFA() {
        return valeurFCFA;
    }

    /**
     * Calcule les frais de dossier (2% du montant).
     */
    public MontantCredit calculerFraisDossier() {
        long frais = Math.round(this.valeurFCFA * 0.02);
        return new MontantCredit(frais, true);
    }

    /**
     * Additionne deux montants de crédit.
     */
    public MontantCredit ajouterMontant(MontantCredit autre) {
        Objects.requireNonNull(autre, "Le montant à ajouter ne peut pas être null");
        return new MontantCredit(this.valeurFCFA + autre.valeurFCFA, true);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MontantCredit that)) return false;
        return valeurFCFA == that.valeurFCFA;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(valeurFCFA);
    }

    @Override
    public String toString() {
        return String.format("%,d FCFA", valeurFCFA);
    }
}
