package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.exception.ConflictException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.PaiementMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequestDTO;
import tn.esprit.autoloc.web.dto.PaiementRequestDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final ContratMapper contratMapper;
    private final IReservationRepository reservationRepository;
    private final PaiementMapper paiementMapper;

    @Override
    @Transactional
    public ContratDTO create(ContratRequestDTO request) {
        verifierTotalPaiements(request);
        Reservation reservation = trouverReservation(request.reservationId());
        verifierReservationLibre(reservation, null);
        Contrat entite = contratMapper.toEntity(request);
        entite.setReservation(reservation);
        if (request.paiements() != null) {
            for (PaiementRequestDTO paiementDto : request.paiements()) {
                Paiement paiement = paiementMapper.toEntity(paiementDto);
                paiement.setContrat(entite);
                entite.getPaiements().add(paiement);
            }
        }
        return contratMapper.toDto(contratRepository.save(entite));
    }

    @Override
    public ContratDTO findById(Long id) {
        return contratMapper.toDto(trouverContrat(id));
    }

    @Override
    public List<ContratDTO> findAll() {
        return contratRepository.findAll().stream().map(contratMapper::toDto).toList();
    }

    @Override
    @Transactional
    public ContratDTO update(Long id, ContratRequestDTO request) {
        Contrat entite = trouverContrat(id);
        Reservation reservation = trouverReservation(request.reservationId());
        verifierReservationLibre(reservation, id);
        contratMapper.updateEntity(entite, request);
        entite.setReservation(reservation);
        return contratMapper.toDto(contratRepository.saveAndFlush(entite));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Contrat contrat = trouverContrat(id);
        // Association bidirectionnelle : on rompt le lien côté réservation, sinon Hibernate refuse la suppression.
        if (contrat.getReservation() != null) {
            contrat.getReservation().setContrat(null);
        }
        contratRepository.delete(contrat);
        contratRepository.flush();
    }

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin ne peut pas être antérieure à la date de début");
        }
        List<Reservation> reservations = reservationRepository.findByDateDebutAndDateFin(dateDebut, dateFin);
        if (reservations.isEmpty()) {
            throw new ResourceNotFoundException("Aucune réservation trouvée du " + dateDebut + " au " + dateFin);
        }
        List<Reservation> candidates = reservations.stream()
                .filter(r -> r.getContrat() == null && r.getStatut() != StatutReservation.ANNULEE)
                .toList();
        if (candidates.isEmpty()) {
            throw new ConflictException("Toutes les réservations de cette période ont déjà un contrat ou sont annulées");
        }
        if (candidates.size() > 1) {
            throw new ConflictException("Plusieurs réservations correspondent à ces dates : affectation ambiguë");
        }
        Reservation reservation = candidates.get(0);
        if (reservation.getVehicule() == null) {
            throw new IllegalArgumentException("La réservation " + reservation.getIdReservation() + " n'a pas de véhicule");
        }

        Contrat contrat = new Contrat();
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(TarifUtils.calculerMontant(reservation.getVehicule().getTarifJournalier(), dateDebut, dateFin));
        contrat.setValide(true);
        contrat.setReservation(reservation);
        Contrat sauve = contratRepository.save(contrat);

        reservation.setContrat(sauve);
        return contratMapper.toDto(sauve);
    }

    private void verifierTotalPaiements(ContratRequestDTO request) {
        if (request.paiements() == null) {
            return;
        }
        BigDecimal total = request.paiements().stream()
                .map(PaiementRequestDTO::montant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (total.compareTo(request.montantTotal()) > 0) {
            throw new IllegalArgumentException("La somme des paiements dépasse le montant total du contrat");
        }
    }

    private void verifierReservationLibre(Reservation reservation, Long idContratCourant) {
        Contrat existant = reservation.getContrat();
        if (existant != null && !existant.getIdContrat().equals(idContratCourant)) {
            throw new ConflictException("La réservation " + reservation.getIdReservation() + " possède déjà un contrat");
        }
    }

    private Reservation trouverReservation(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    private Contrat trouverContrat(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }
}
