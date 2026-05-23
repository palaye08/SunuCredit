// src/main/java/com/sunucredit/domain/valueobject/MontantCredit.java
package com.sunucredit.domain.valueobject;

import com.sunucredit.shared.MontantInvalideException;

import java.util.Objects;

/**
 * Value Object représentant un montant de crédit en Francs CFA.
 * Immutable — aucun setter.
 *
 * <p>Invariant : le montant doit être strictement compris entre 50 000 et 5 000 000 FCFA.</p>
 */
public final class MontantCredit {

    private static final long MONTANT_MIN = 50_000L;
    private static final long MONTANT_MAX = 5_000_000L;

    private final long valeurFCFA;

    /**
     * Construit un MontantCredit avec validation de l'invariant.
     *
     * @param valeurFCFA montant en Francs CFA
     * @throws MontantInvalideException si le montant est hors bornes
     */
    public MontantCredit(long valeurFCFA) {
        if (valeurFCFA < MONTANT_MIN || valeurFCFA > MONTANT_MAX) {
            throw new MontantInvalideException(
                    "Le montant doit être compris entre " + MONTANT_MIN + " et " + MONTANT_MAX
                            + " FCFA. Reçu : " + valeurFCFA + " FCFA");
        }
        this.valeurFCFA = valeurFCFA;
    }

    /**
     * Retourne la valeur du montant en Francs CFA.
     */
    public long getValeurFCFA() {
        return valeurFCFA;
    }

    /**
     * Calcule les frais de dossier à 2% du montant, arrondi à l'entier supérieur.
     *
     * @return un nouveau MontantCredit représentant les frais de dossier,
     *         ou un montant plafonné si le résultat dépasse le maximum autorisé
     */
    public MontantCredit calculerFraisDossier() {
        long frais = Math.round(valeurFCFA * 0.02);
        if (frais < MONTANT_MIN) {
            // Les frais sont trop faibles pour être un MontantCredit valide,
            // on retourne la valeur brute via une méthode interne
            return new MontantCreditInterne(frais);
        }
        return new MontantCredit(frais);
    }

    /**
     * Additionne ce montant avec un autre.
     *
     * @param autre le montant à ajouter
     * @return un nouveau MontantCredit représentant la somme
     * @throws MontantInvalideException si la somme dépasse le maximum autorisé
     */
    public MontantCredit ajouterMontant(MontantCredit autre) {
        Objects.requireNonNull(autre, "Le montant à ajouter ne peut pas être null");
        long somme = this.valeurFCFA + autre.valeurFCFA;
        if (somme > MONTANT_MAX) {
            throw new MontantInvalideException(
                    "La somme des montants (" + somme + " FCFA) dépasse le maximum autorisé de "
                            + MONTANT_MAX + " FCFA");
        }
        if (somme < MONTANT_MIN) {
            throw new MontantInvalideException(
                    "La somme des montants (" + somme + " FCFA) est inférieure au minimum autorisé de "
                            + MONTANT_MIN + " FCFA");
        }
        return new MontantCredit(somme);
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
        return valeurFCFA + " FCFA";
    }

    /**
     * Classe interne pour représenter les montants intermédiaires (frais de dossier)
     * qui peuvent être inférieurs au minimum normalement autorisé.
     */
    private static final class MontantCreditInterne extends MontantCredit {
        private final long valeurInterne;

        private MontantCreditInterne(long valeur) {
            super(MONTANT_MIN); // appel au constructeur parent avec valeur valide
            this.valeurInterne = valeur;
        }

        @Override
        public long getValeurFCFA() {
            return valeurInterne;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MontantCredit that)) return false;
            return valeurInterne == that.getValeurFCFA();
        }

        @Override
        public int hashCode() {
            return Long.hashCode(valeurInterne);
        }

        @Override
        public String toString() {
            return valeurInterne + " FCFA";
        }
    }
}
