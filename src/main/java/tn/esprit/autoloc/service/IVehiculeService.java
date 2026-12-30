package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;

import java.util.List;

public interface IVehiculeService {

    VehiculeDTO create(VehiculeRequestDTO request);

    VehiculeDTO findById(Long id);

    List<VehiculeDTO> findAll();

    VehiculeDTO update(Long id, VehiculeRequestDTO request);

    void deleteById(Long id);

    /** Service d'affectation 2 : ajoute un équipement à un véhicule. */
    VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement);

    /** Service d'affectation 3 : ouvre une maintenance (début aujourd'hui) sur le véhicule d'immatriculation donnée. */
    VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation);
}
