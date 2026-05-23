// src/main/java/com/sunucredit/domain/valueobject/DocumentGarantie.java
package com.sunucredit.domain.valueobject;

import java.util.Objects;

/**
 * Value Object représentant un document de garantie.
 * Immutable — aucun setter.
 */
public final class DocumentGarantie {

    private final String reference;

    /**
     * Construit un DocumentGarantie avec validation de l'invariant.
     *
     * @param reference référence du document (non null, non vide)
     */
    public DocumentGarantie(String reference) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("Référence document obligatoire");
        }
        this.reference = reference;
    }

    public String getReference() {
        return reference;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DocumentGarantie that)) return false;
        return reference.toUpperCase().equals(that.reference.toUpperCase());
    }

    @Override
    public int hashCode() {
        return reference.toUpperCase().hashCode();
    }

    @Override
    public String toString() {
        return reference;
    }
}
