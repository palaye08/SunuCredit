// src/main/java/com/sunucredit/shared/GarantieInsuffisanteException.java
package com.sunucredit.shared;

/**
 * Levée lorsqu'une demande de crédit ne possède pas assez de documents de garantie
 * pour être validée (minimum 2 requis).
 */
public class GarantieInsuffisanteException extends SunuCreditException {

    public GarantieInsuffisanteException(String message) {
        super(message);
    }

    public GarantieInsuffisanteException(String message, Throwable cause) {
        super(message, cause);
    }
}
