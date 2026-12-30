package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ConflictException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationServiceImpl implements IReservationService {

    private final IReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;
    private final IVehiculeRepository vehiculeRepository;
    private final IClientRepository clientRepository;
    private final IContratRepository contratRepository;

    @Override
    @Transactional
    public ReservationResponseDTO create(ReservationRequestDTO request) {
        validerDates(request.dateDebut(), request.dateFin());
        Reservation entite = reservationMapper.toEntity(request);
        entite.setVehicule(trouverVehicule(request.vehiculeId()));
        if (request.clientId() != null) {
            entite.setClient(trouverClient(request.clientId()));
        }
        return reservationMapper.toDto(reservationRepository.save(entite));
    }

    @Override
    public ReservationResponseDTO findById(Long id) {
        return reservationMapper.toDto(trouverReservation(id));
    }

    @Override
    public List<ReservationResponseDTO> findAll() {
        return reservationRepository.findAll().stream().map(reservationMapper::toDto).toList();
    }

    @Override
    @Transactional
    public ReservationResponseDTO update(Long id, ReservationRequestDTO request) {
        Reservation entite = trouverReservation(id);
        validerDates(request.dateDebut(), request.dateFin());
        Vehicule vehicule = trouverVehicule(request.vehiculeId());
        Client client = request.clientId() == null ? null : trouverClient(request.clientId());
        reservationMapper.updateEntity(entite, request);
        entite.setVehicule(vehicule);
        if (client != null) {
            entite.setClient(client);
        }
        return reservationMapper.toDto(reservationRepository.saveAndFlush(entite));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Reservation reservation = trouverReservation(id);
        if (reservation.getContrat() != null) {
            throw new ConflictException("La réservation " + id + " possède un contrat : supprimer d'abord le contrat");
        }
        reservationRepository.delete(reservation);
        reservationRepository.flush();
    }

    @Override
    @Transactional
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        Reservation reservation = trouverReservation(idReservation);
        List<Client> clients = clientRepository.findByNomIgnoreCaseAndPrenomIgnoreCase(nom, prenom);
        if (clients.isEmpty()) {
            throw new ResourceNotFoundException("Client introuvable : " + prenom + " " + nom);
        }
        if (clients.size() > 1) {
            throw new ConflictException("Plusieurs clients s'appellent " + prenom + " " + nom
                    + " : affectation ambiguë");
        }
        reservation.setClient(clients.get(0));
        return reservationMapper.toDto(reservationRepository.saveAndFlush(reservation));
    }

    /** Une seule transaction : si le contrat échoue, la réservation est annulée (rollback). */
    @Override
    @Transactional
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO) {
        validerDates(requestDTO.dateDebut(), requestDTO.dateFin());
        Vehicule vehicule = trouverVehicule(requestDTO.vehiculeId());
        Client client = requestDTO.clientId() == null ? null : trouverClient(requestDTO.clientId());

        Reservation reservation = new Reservation();
        reservation.setDateDebut(requestDTO.dateDebut());
        reservation.setDateFin(requestDTO.dateFin());
        reservation.setStatut(StatutReservation.CONFIRMEE);
        reservation.setVehicule(vehicule);
        reservation.setClient(client);
        Reservation reservationSauvee = reservationRepository.save(reservation);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(requestDTO.dateSignature());
        contrat.setMontantTotal(requestDTO.montantTotal() != null ? requestDTO.montantTotal()
                : TarifUtils.calculerMontant(vehicule.getTarifJournalier(), requestDTO.dateDebut(), requestDTO.dateFin()));
        contrat.setValide(true);
        contrat.setReservation(reservationSauvee);
        contratRepository.save(contrat);

        reservationSauvee.setContrat(contrat);
        return reservationMapper.toDto(reservationSauvee);
    }

    private void validerDates(LocalDate debut, LocalDate fin) {
        if (debut != null && fin != null && fin.isBefore(debut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
    }

    private Vehicule trouverVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    private Client trouverClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }

    private Reservation trouverReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }
}
