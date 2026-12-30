package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Requêtes métier : keyword queries et requêtes JPQL (atelier 7). */
public interface IRequeteMetierService {

    // --- keyword queries ---
    List<ContratDTO> contratsDuClient(String nom, String prenom);

    List<ReservationResponseDTO> reservationsDuClientPourVehicule(Long idClient, Long idVehicule,
                                                                  LocalDate debut, LocalDate fin);

    List<AgenceDTO> agencesAvecContratSuperieurA(BigDecimal montant);

    // --- JPQL ---
    List<VehiculeDTO> vehiculesDisponibles(String ville, CategorieVehicule categorie, LocalDate debut, LocalDate fin);

    List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence();

    List<ContratDTO> contratsArrivantAEcheance(int heures);

    List<TopClientDTO> top5ClientsParReservations();
}
