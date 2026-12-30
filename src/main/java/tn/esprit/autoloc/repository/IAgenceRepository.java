package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Agence;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    // ---------- Requête keyword (atelier 7) ----------

    // 3. Agences ayant au moins un contrat dont le montant total dépasse un montant donné
    //    (agence -> véhicules -> réservations -> contrat -> montantTotal)
    List<Agence> findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(BigDecimal montant);
}
