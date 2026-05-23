// src/main/java/com/sunucredit/importation/ImportateurFluxCredit.java
package com.sunucredit.importation;

import com.sunucredit.application.AnalyseCreditService;
import com.sunucredit.domain.DemandeCredit;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Importateur de flux de demandes de crédit.
 */
public class ImportateurFluxCredit {

    private final AnalyseCreditService service;

    /**
     * Construit l'importateur avec le service applicatif requis.
     */
    public ImportateurFluxCredit(AnalyseCreditService service) {
        this.service = service;
    }

    /**
     * Traite un flux de lignes brutes et retourne les demandes de crédit valides importées.
     */
    public List<DemandeCredit> traiterFlux(Stream<String> lignesBrutes) {
        return lignesBrutes
            .filter(ligne -> ligne != null && !ligne.isBlank())
            .map(this::parserLigne)
            .filter(Optional::isPresent)
            .map(opt -> opt.orElseThrow(() -> new IllegalStateException("Demande absente")))
            .collect(Collectors.toList());
    }

    /**
     * Découpe et parse une ligne du flux.
     */
    private Optional<DemandeCredit> parserLigne(String ligne) {
        try {
            String[] colonnes = ligne.split(";");
            return colonnes.length < 4
                ? Optional.empty()
                : Optional.of(service.soumettreDemandeCredit(
                    colonnes[0].trim(),
                    Long.parseLong(colonnes[1].trim()),
                    Integer.parseInt(colonnes[2].trim()),
                    Arrays.asList(colonnes[3].trim().split(","))
                ));
        } catch (Exception e) {
            System.err.println("[FLUX] Ligne ignorée : " + ligne + " — " + e.getMessage());
            return Optional.empty();
        }
    }
}
