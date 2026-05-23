// src/main/java/com/sunucredit/infrastructure/InMemoryDemandeCreditRepository.java
package com.sunucredit.infrastructure;

import com.sunucredit.domain.DemandeCredit;
import com.sunucredit.domain.StatutDemande;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implémentation en mémoire du repository de demandes de crédit.
 * Utilise une HashMap interne pour le stockage.
 */
public class InMemoryDemandeCreditRepository implements DemandeCreditRepository {

    private final Map<String, DemandeCredit> store = new HashMap<>();

    @Override
    public Optional<DemandeCredit> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<DemandeCredit> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<DemandeCredit> findByStatut(StatutDemande statut) {
        return store.values().stream()
                .filter(d -> d.getStatut() == statut)
                .collect(Collectors.toList());
    }

    @Override
    public void save(DemandeCredit demande) {
        store.put(demande.getIdDemande(), demande);
    }
}
