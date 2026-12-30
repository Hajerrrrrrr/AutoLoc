package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;

@Component
public class ReservationMapper {

    public Reservation toEntity(ReservationRequestDTO dto) {
        Reservation reservation = new Reservation();
        updateEntity(reservation, dto);
        return reservation;
    }

    public void updateEntity(Reservation reservation, ReservationRequestDTO dto) {
        reservation.setDateDebut(dto.dateDebut());
        reservation.setDateFin(dto.dateFin());
        reservation.setStatut(dto.statut());
    }

    public ReservationResponseDTO toDto(Reservation reservation) {
        Client client = reservation.getClient();
        return new ReservationResponseDTO(reservation.getIdReservation(), reservation.getDateDebut(),
                reservation.getDateFin(), reservation.getStatut(),
                reservation.getVehicule() == null ? null : reservation.getVehicule().getIdVehicule(),
                client == null ? null : client.getIdClient(),
                client == null ? null : client.getNom(),
                client == null ? null : client.getPrenom(),
                reservation.getContrat() == null ? null : reservation.getContrat().getIdContrat());
    }
}
