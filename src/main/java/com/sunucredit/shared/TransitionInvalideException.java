// src/main/java/com/sunucredit/shared/TransitionInvalideException.java
package com.sunucredit.shared;

/**
 * Levée lorsqu'une transition d'état est interdite dans le cycle de vie d'une demande de crédit.
 */
public class TransitionInvalideException extends SunuCreditException {

    public TransitionInvalideException(String message) {
        super(message);
    }

    public TransitionInvalideException(String message, Throwable cause) {
        super(message, cause);
    }
}
