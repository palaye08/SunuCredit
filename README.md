# SunuCredit — Système d'Octroi de Crédit (Microfinance)

> Projet Maven Java 17 — Architecture DDD (Domain-Driven Design)  
> Institution de microfinance au Sénégal

---

## Partie 1 : Audit Architectural et Analyse Critique

### Question 1 — Héritage et Principe de Liskov (LSP)

**Problème : `DemandeCredit extends CompteClient` est conceptuellement faux.**

L'héritage exprime une relation **"est-un"** (*is-a*). Or, une demande de crédit **n'est pas** un compte client. Ce sont deux concepts métier fondamentalement distincts :

- Un `CompteClient` représente un compte bancaire actif avec un solde, un numéro de compte, un historique de transactions.
- Une `DemandeCredit` représente une **requête ponctuelle** d'un client pour obtenir un financement, avec un montant souhaité, une durée, des garanties, et un statut de traitement.

La relation réelle est **"appartient-à"** (*has-a*) : une demande de crédit **est associée à** un client (et éventuellement à son compte), mais elle ne **se substitue pas** à un compte.

**Violation du LSP (Liskov Substitution Principle) :**

Le LSP stipule qu'un objet d'une sous-classe doit pouvoir **remplacer** un objet de sa classe parente **sans altérer le comportement correct** du programme. Or :

```java
// Ce code compile mais est sémantiquement ABSURDE
public void crediterCompte(CompteClient compte, double montant) {
    compte.setSolde(compte.getSolde() + montant);
}

// Avec l'héritage fautif, ceci est autorisé :
DemandeCredit demande = new DemandeCredit(...);
crediterCompte(demande, 50000); // ⚠️ On crédite une DEMANDE ?!
```

Une `DemandeCredit` n'a pas de numéro de compte actif, pas de solde, pas d'opérations bancaires. La substituer à un `CompteClient` produit un comportement **incohérent et dangereux**.

**Solution correcte — COMPOSITION :**

```java
public class DemandeCredit {
    private final String idClient;          // Référence vers le client
    private final MontantCredit montant;    // Montant demandé
    private final DureeCredit duree;        // Durée du crédit
    // ... PAS d'extends CompteClient
}
```

La `DemandeCredit` **possède une référence** vers le client (`idClient`) au lieu d'hériter de `CompteClient`. Cela respecte le principe de composition over inheritance et le LSP.

---

### Question 2 — Fuite d'Abstraction (Leaky Abstraction)

**Problème : `getDocumentsGarantie()` retourne la référence directe vers la `List<String>` interne.**

```java
// Code dangereux — getter naïf
public List<String> getDocumentsGarantie() {
    return this.documentsGarantie; // ⚠️ Référence directe !
}
```

**L'encapsulation est totalement détruite.** N'importe quel code externe peut manipuler l'état interne de l'objet sans passer par aucune règle métier :

```java
DemandeCredit demande = new DemandeCredit(...);

// Suppression silencieuse de TOUTES les garanties
demande.getDocumentsGarantie().clear();

// Injection d'un faux document sans aucune validation
demande.getDocumentsGarantie().add("FAUX_DOCUMENT");

// L'objet est maintenant dans un état corrompu
// et AUCUNE exception n'a été levée !
```

Cela viole le principe fondamental d'**encapsulation** : l'objet ne contrôle plus ses propres invariants. Un code distant peut corrompre silencieusement l'état d'une demande de crédit, ce qui dans un contexte bancaire peut mener à :
- Validation de demandes sans garanties suffisantes
- Injection de documents frauduleux
- Incohérence des données en base

**Solution — Copie défensive :**

```java
// Retourner une vue non modifiable
public List<DocumentGarantie> getGaranties() {
    return Collections.unmodifiableList(this.garanties);
}
```

Toute tentative de modification via `getGaranties().add(...)` ou `getGaranties().clear()` lèvera une `UnsupportedOperationException`. L'état interne de l'entité est **protégé**. Les modifications ne peuvent se faire que via les méthodes métier contrôlées de l'entité.

---

### Question 3 — Obsession des Primitifs (Primitive Obsession)

#### 3a) Pourquoi `double` est une faute professionnelle en domaine bancaire

Les types `double` et `float` utilisent la **virgule flottante binaire IEEE 754**, qui **ne peut pas représenter exactement** les fractions décimales courantes :

```java
System.out.println(0.1 + 0.2);           // 0.30000000000000004 ≠ 0.3
System.out.println(1_500_000 * 0.02);     // 29999.999999999996 ≠ 30000
System.out.println(1.0 - 0.9);            // 0.09999999999999998 ≠ 0.1
```

Dans un domaine financier, ces erreurs d'arrondi sont **inacceptables** :
- Un calcul de frais de dossier à 2% sur 1 500 000 FCFA doit donner **exactement** 30 000 FCFA, pas 29 999,999999...
- Sur des milliers de transactions, les erreurs s'accumulent et créent des écarts comptables non réconciliables
- Des audits financiers échoueront si les centimes ne tombent pas juste

**Solutions correctes :**
1. **`BigDecimal`** avec `RoundingMode` explicite (approche standard Java)
2. **`long` en unité monétaire minimale** : travailler en francs CFA entiers (puisque le FCFA n'a pas de sous-unité). C'est l'approche choisie dans ce projet avec le Value Object `MontantCredit` qui encapsule un `long valeurFCFA`.

#### 3b) Pourquoi `String` pour le statut est dangereux

```java
// Tous ces appels compilent, mais seul le premier est correct !
demande.setStatut("VALIDE");    // correct
demande.setStatut("valide");    // compile, mais incorrect (casse)
demande.setStatut("VALIIDE");   // compile, mais typo
demande.setStatut("EN COURS");  // compile, mais valeur inventée
demande.setStatut("");          // compile, mais vide
```

C'est du **"stringly typed code"** — aucun contrôle à la compilation, les erreurs ne se manifestent qu'à l'exécution (ou pire, silencieusement).

**Violation du cycle de vie métier :**
Avec un simple `setStatut(String)`, rien n'empêche une transition illégale :

```java
demande.setStatut("REJETE");
demande.setStatut("NOUVEAU"); // ⚠️ Un dossier rejeté redevient nouveau ?!
```

**Solution DDD — Enum + transitions contrôlées :**

```java
public enum StatutDemande {
    NOUVEAU, EN_ANALYSE, VALIDE, REJETE;

    public boolean peutTransitionnerVers(StatutDemande cible) {
        return switch (this) {
            case NOUVEAU     -> cible == EN_ANALYSE;
            case EN_ANALYSE  -> cible == VALIDE || cible == REJETE;
            case VALIDE      -> false; // état final
            case REJETE      -> false; // état final
        };
    }
}
```

Les transitions sont encapsulées dans l'entité via des méthodes métier explicites (`mettreEnAnalyse()`, `valider()`, `rejeter()`) qui valident chaque transition et lèvent une `TransitionInvalideException` en cas de violation.

---

### Question 4 — Modèle Anémique vs Modèle Riche (DDD)

**Problème : Le modèle anémique place toute la logique métier dans le service.**

Dans un modèle anémique, `DemandeCredit` n'est qu'un sac de données (getters/setters) et `AnalyseCreditService` contient **toute** la logique :

```java
// ❌ Modèle Anémique — le service fait TOUT
public class AnalyseCreditService {
    public boolean aAssezDeGaranties(DemandeCredit d) {
        return d.getDocumentsGarantie().size() >= 2;  // Fouille dans les données
    }
    public double calculerFrais(DemandeCredit d) {
        return d.getMontant() * 0.02;  // Manipule les internes
    }
    public void valider(DemandeCredit d) {
        d.setStatut("VALIDE");  // Mutation directe sans contrôle
    }
}
```

**Solution — Modèle Riche (DDD) :**

Les responsabilités suivantes doivent être **retirées du service** et **encapsulées dans l'entité** `DemandeCredit` :

| Responsabilité | Méthode dans `DemandeCredit` | Justification |
|---|---|---|
| Vérification des garanties | `boolean aAssezDeGaranties()` | Invariant de l'entité |
| Calcul des frais de dossier | `MontantCredit calculerFraisDossier()` | Logique liée au montant de la demande |
| Calcul du montant total | `MontantCredit calculerMontantTotal()` | Sous-total + frais |
| Passage en analyse | `void mettreEnAnalyse()` | Transition d'état avec validation |
| Validation | `void valider()` | Transition + vérification des invariants |
| Rejet | `void rejeter()` | Transition d'état avec validation |

**Le service `AnalyseCreditService` ne conserve que l'ORCHESTRATION :**

```java
// ✅ Modèle Riche — le service orchestre, l'entité décide
public class AnalyseCreditServiceImpl extends AnalyseCreditService {
    public void prendreDecision(String idDemande) {
        DemandeCredit demande = repository.findById(idDemande)
            .orElseThrow(() -> new IllegalArgumentException("Demande introuvable"));

        if (demande.aAssezDeGaranties()) {
            demande.valider();    // L'entité valide ses propres invariants
        } else {
            demande.rejeter();    // L'entité contrôle la transition
        }

        repository.save(demande); // Le service persiste
    }
}
```

Le service ne manipule **jamais** directement les données internes de l'entité. Il se contente de :
1. **Récupérer** la demande depuis le repository
2. **Appeler** les méthodes métier de l'entité
3. **Persister** le résultat

---

## Architecture du Projet

```
SunuCredit/
├── pom.xml
├── .gitignore
├── README.md
└── src/
    └── main/
        └── java/
            └── com/
                └── sunucredit/
                    ├── Main.java
                    ├── shared/
                    │   ├── SunuCreditException.java
                    │   ├── MontantInvalideException.java
                    │   ├── DureeInvalideException.java
                    │   ├── TransitionInvalideException.java
                    │   └── GarantieInsuffisanteException.java
                    ├── domain/
                    │   ├── StatutDemande.java
                    │   ├── DemandeCredit.java
                    │   └── valueobject/
                    │       ├── MontantCredit.java
                    │       ├── DureeCredit.java
                    │       └── DocumentGarantie.java
                    ├── application/
                    │   ├── AnalyseCreditService.java
                    │   └── AnalyseCreditServiceImpl.java
                    ├── infrastructure/
                    │   ├── DemandeCreditRepository.java
                    │   └── InMemoryDemandeCreditRepository.java
                    └── importation/
                        └── ImportateurFluxCredit.java
```

## Prérequis

- **Java 17+** (LTS)
- **Maven 3.8+**

## Build

```bash
mvn clean compile
```

## Tests

```bash
mvn clean test
```

## Git

```bash
git init
git add .
git commit -m "init: architecture DDD SunuCredit"
git branch -M main
git remote add origin <URL_DU_REPO>
git push -u origin main
```

---

## Principes Appliqués

| Principe | Application |
|---|---|
| **LSP** (Liskov) | Composition au lieu d'héritage abusif |
| **Encapsulation** | Copies défensives, listes non modifiables |
| **Value Objects** | `MontantCredit`, `DureeCredit`, `DocumentGarantie` — immutables |
| **Entité Riche** | `DemandeCredit` encapsule sa logique métier |
| **No Primitive Obsession** | `long` pour les montants, `enum` pour les statuts |
| **Service = Orchestration** | `AnalyseCreditService` ne fait que coordonner |
