// src/main/java/com/sunucredit/domain/valueobject/DocumentGarantie.java
package com.sunucredit.domain.valueobject;

import java.util.Objects;

/**
 * Value Object représentant un document de garantie identifié par sa référence.
 * Immutable — aucun setter.
 *
 * <p>L'égalité est basée sur la référence, en ignorant la casse.</p>
 */
public final class DocumentGarantie {

    private final String reference;

    /**
     * Construit un DocumentGarantie avec validation.
     *
     * @param reference référence du document (non null, non vide)
     * @throws NullPointerException si la référence est null
     * @throws IllegalArgumentException si la référence est vide ou ne contient que des espaces
     */
    public DocumentGarantie(String reference) {
        Objects.requireNonNull(reference, "La référence du document ne peut pas être null");
        if (reference.isBlank()) {
            throw new IllegalArgumentException("La référence du document ne peut pas être vide");
        }
        this.reference = reference;
    }

    /**
     * Retourne la référence du document.
     */
    public String getReference() {
        return reference;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DocumentGarantie that)) return false;
        return reference.equalsIgnoreCase(that.reference);
    }

    @Override
    public int hashCode() {
        return reference.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return reference;
    }
}
