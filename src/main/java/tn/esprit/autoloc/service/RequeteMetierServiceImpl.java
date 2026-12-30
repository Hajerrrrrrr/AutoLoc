package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.mapper.AgenceMapper;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RequeteMetierServiceImpl implements IRequeteMetierService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;

    private final ContratMapper contratMapper;
    private final ReservationMapper reservationMapper;
    private final AgenceMapper agenceMapper;
    private final VehiculeMapper vehiculeMapper;

    // ------------------------------------------------------------ keyword queries

    @Override
    public List<ContratDTO> contratsDuClient(String nom, String prenom) {
        return contratRepository.findByReservationClientNomAndReservationClientPrenom(nom, prenom)
                .stream().map(contratMapper::toDto).toList();
    }

    @Override
    public List<ReservationResponseDTO> reservationsDuClientPourVehicule(Long idClient, Long idVehicule,
                                                                         LocalDate debut, LocalDate fin) {
        verifierPeriode(debut, fin);
        return reservationRepository
                .findByClientIdClientAndVehiculeIdVehiculeAndDateFinBetweenOrderByDateFinDesc(
                        idClient, idVehicule, debut, fin)
                .stream().map(reservationMapper::toDto).toList();
    }

    @Override
    public List<AgenceDTO> agencesAvecContratSuperieurA(BigDecimal montant) {
        return agenceRepository.findDistinctByVehiculesReservationsContratMontantTotalGreaterThan(montant)
                .stream().map(agenceMapper::toDto).toList();
    }

    // ------------------------------------------------------------ JPQL

    @Override
    public List<VehiculeDTO> vehiculesDisponibles(String ville, CategorieVehicule categorie,
                                                  LocalDate debut, LocalDate fin) {
        verifierPeriode(debut, fin);
        return vehiculeRepository.findVehiculesDisponibles(
                        ville, categorie, debut, fin, StatutVehicule.MAINTENANCE, StatutReservation.ANNULEE)
                .stream().map(vehiculeMapper::toDto).toList();
    }

    @Override
    public List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence() {
        return contratRepository.chiffreAffairesParAgence();
    }

    @Override
    public List<ContratDTO> contratsArrivantAEcheance(int heures) {
        if (heures <= 0) {
            throw new IllegalArgumentException("Le nombre d'heures doit être strictement positif");
        }
        // Les dates de fin sont des dates (sans heure) : on convertit l'horizon « maintenant + N heures » en date.
        LocalDate aujourdhui = LocalDate.now();
        LocalDate limite = LocalDateTime.now().plusHours(heures).toLocalDate();
        return contratRepository.findContratsArrivantAEcheance(aujourdhui, limite)
                .stream().map(contratMapper::toDto).toList();
    }

    @Override
    public List<TopClientDTO> top5ClientsParReservations() {
        return reservationRepository.findTopClients(PageRequest.of(0, 5));
    }

    private void verifierPeriode(LocalDate debut, LocalDate fin) {
        if (debut.isAfter(fin)) {
            throw new IllegalArgumentException("La date de début doit être antérieure ou égale à la date de fin");
        }
    }
}
