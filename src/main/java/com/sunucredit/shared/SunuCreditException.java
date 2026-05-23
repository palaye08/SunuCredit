// src/main/java/com/sunucredit/shared/SunuCreditException.java
package com.sunucredit.shared;

/**
 * Exception de base pour toutes les erreurs métier du système SunuCredit.
 */
public class SunuCreditException extends RuntimeException {

    public SunuCreditException(String message) {
        super(message);
    }

    public SunuCreditException(String message, Throwable cause) {
        super(message, cause);
    }
}
