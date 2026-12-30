package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ContratRequestDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratService {

    ContratDTO create(ContratRequestDTO request);

    ContratDTO findById(Long id);

    List<ContratDTO> findAll();

    ContratDTO update(Long id, ContratRequestDTO request);

    void deleteById(Long id);

    /** Service d'affectation 4 : crée le contrat de la réservation identifiée par ses dates de début et de fin. */
    ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin);
}
