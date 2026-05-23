// src/main/java/com/sunucredit/shared/DureeInvalideException.java
package com.sunucredit.shared;

/**
 * Levée lorsqu'une durée de crédit est en dehors des bornes autorisées (3 — 60 mois).
 */
public class DureeInvalideException extends SunuCreditException {

    public DureeInvalideException(String message) {
        super(message);
    }

    public DureeInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}
