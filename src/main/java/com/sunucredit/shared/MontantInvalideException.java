// src/main/java/com/sunucredit/shared/MontantInvalideException.java
package com.sunucredit.shared;

/**
 * Levée lorsqu'un montant de crédit est en dehors des bornes autorisées (50 000 — 5 000 000 FCFA).
 */
public class MontantInvalideException extends SunuCreditException {

    public MontantInvalideException(String message) {
        super(message);
    }

    public MontantInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}
