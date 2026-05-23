// src/main/java/com/sunucredit/Main.java
package com.sunucredit;

import com.sunucredit.application.AnalyseCreditService;
import com.sunucredit.application.AnalyseCreditServiceImpl;
import com.sunucredit.domain.DemandeCredit;
import com.sunucredit.domain.StatutDemande;
import com.sunucredit.domain.valueobject.DocumentGarantie;
import com.sunucredit.domain.valueobject.DureeCredit;
import com.sunucredit.domain.valueobject.MontantCredit;
import com.sunucredit.importation.ImportateurFluxCredit;
import com.sunucredit.infrastructure.DemandeCreditRepository;
import com.sunucredit.infrastructure.InMemoryDemandeCreditRepository;
import com.sunucredit.shared.DureeInvalideException;
import com.sunucredit.shared.MontantInvalideException;
import com.sunucredit.shared.TransitionInvalideException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Point d'entrée principal du système SunuCredit.
 * Démonstration des fonctionnalités.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=======================================================");
        System.out.println("DÉMARRAGE DE LA DÉMONSTRATION SUNUCREDIT");
        System.out.println("=======================================================\n");

        DemandeCreditRepository repository = new InMemoryDemandeCreditRepository();
        AnalyseCreditService service = new AnalyseCreditServiceImpl(repository);
        ImportateurFluxCredit importateur = new ImportateurFluxCredit(service);

        // ── PARTIE 1 : Flux normal ─────────────────────────
        System.out.println("── PARTIE 1 : Flux normal ──");
        try {
            // 1. Crée une demande
            DemandeCredit demande = service.soumettreDemandeCredit(
                "CL-001",
                1_500_000L,
                12,
                Arrays.asList("TITRE_FONCIER", "CONTRAT_TRAVAIL")
            );
            // 2. Affiche statut
            System.out.println("Demande créée : " + demande.getIdDemande() + " — Statut : " + demande.getStatut());
            
            // 3. Affiche le montant total avec frais
            System.out.println("Montant total (avec frais 2%) : " + demande.calculerMontantTotal());

            // 4. Passe EN_ANALYSE
            service.instruireEnAnalyse(demande.getIdDemande());
            // Fetch updated from repo
            demande = service.rechercherParId(demande.getIdDemande()).orElseThrow();
            System.out.println("Statut après instruction : " + demande.getStatut());

            // 5. Prend une décision
            service.prendreDecision(demande.getIdDemande());
            demande = service.rechercherParId(demande.getIdDemande()).orElseThrow();
            System.out.println("✓ Décision : " + demande.getStatut());
        } catch (Exception e) {
            System.err.println("Erreur inattendue dans la partie 1 : " + e.getMessage());
        }
        System.out.println();

        // ── PARTIE 2 : Violation d'invariant ──────────────
        System.out.println("── PARTIE 2 : Violation d'invariant ──");
        // 6. Tente de créer une demande avec montant = 30_000 FCFA (< 50 000)
        try {
            service.soumettreDemandeCredit(
                "CL-002",
                30_000L,
                12,
                Arrays.asList("TITRE_FONCIER", "CONTRAT_TRAVAIL")
            );
        } catch (MontantInvalideException e) {
            System.out.println("✗ " + e.getMessage());
        }

        // 7. Tente de créer une demande avec durée = 2 mois (< 3)
        try {
            service.soumettreDemandeCredit(
                "CL-003",
                1_000_000L,
                2,
                Arrays.asList("TITRE_FONCIER", "CONTRAT_TRAVAIL")
            );
        } catch (DureeInvalideException e) {
            System.out.println("✗ " + e.getMessage());
        }
        System.out.println();

        // ── PARTIE 3 : Transition invalide ────────────────
        System.out.println("── PARTIE 3 : Transition invalide ──");
        // 8. Crée une demande, tente valider() SANS passer par EN_ANALYSE
        try {
            DemandeCredit demandeDirecte = new DemandeCredit(
                "CL-004",
                new MontantCredit(1_000_000L),
                new DureeCredit(12),
                Arrays.asList(new DocumentGarantie("TITRE_FONCIER"), new DocumentGarantie("CONTRAT_TRAVAIL"))
            );
            demandeDirecte.valider();
        } catch (TransitionInvalideException e) {
            System.out.println("✗ " + e.getMessage());
        }
        System.out.println();

        // ── PARTIE 4 : Traitement flux corrompu ───────────
        System.out.println("── PARTIE 4 : Traitement flux corrompu ──");
        Stream<String> flux = Stream.of(
            "CL-778;1500000;12;TITRE_FONCIER,CONTRAT_TRAVAIL",
            "",
            "CL-999;abc;12;GARANTIE1,GARANTIE2",
            "CL-888;200000;-5;GAR1,GAR2",
            "CL-555;75000;6;SEUL_DOCUMENT"
        );

        List<DemandeCredit> importees = importateur.traiterFlux(flux);
        System.out.println("Demandes valides importées : " + importees.size() + "/5");
        
        System.out.println("\nDétail des demandes importées :");
        importees.forEach(d -> System.out.println(" - " + d));
    }
}
