package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;

import java.util.List;

public interface IReservationService {

    ReservationResponseDTO create(ReservationRequestDTO request);

    ReservationResponseDTO findById(Long id);

    List<ReservationResponseDTO> findAll();

    ReservationResponseDTO update(Long id, ReservationRequestDTO request);

    void deleteById(Long id);

    /** Service d'affectation 1 : rattache la réservation au client identifié par son nom et son prénom. */
    ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom);

    /** Service d'affectation 5 : crée la réservation et son contrat dans une seule transaction. */
    ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO requestDTO);
}
