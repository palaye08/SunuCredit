// src/main/java/com/sunucredit/importation/ImportateurFluxCredit.java
package com.sunucredit.importation;

import com.sunucredit.domain.DemandeCredit;

import java.util.List;
import java.util.stream.Stream;

/**
 * Importateur de flux de demandes de crédit depuis des données brutes.
 *
 * <p>Traite un flux de lignes brutes (CSV, texte, etc.) et les convertit
 * en demandes de crédit validées.</p>
 */
public class ImportateurFluxCredit {

    /**
     * Traite un flux de lignes brutes et les convertit en demandes de crédit.
     *
     * @param lignesBrutes flux de lignes à traiter
     * @return liste des demandes de crédit créées
     */
    public List<DemandeCredit> traiterFlux(Stream<String> lignesBrutes) {
        throw new UnsupportedOperationException("TODO - Partie 3");
    }
}
