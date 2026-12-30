package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;

import java.util.List;

@Component
public class VehiculeMapper {

    public Vehicule toEntity(VehiculeRequestDTO dto) {
        Vehicule vehicule = new Vehicule();
        updateEntity(vehicule, dto);
        return vehicule;
    }

    /** Copie les attributs simples. Les associations (agence, équipements) sont gérées par le service. */
    public void updateEntity(Vehicule vehicule, VehiculeRequestDTO dto) {
        vehicule.setImmatriculation(dto.immatriculation());
        vehicule.setMarque(dto.marque());
        vehicule.setModele(dto.modele());
        vehicule.setCategorie(dto.categorie());
        vehicule.setTarifJournalier(dto.tarifJournalier());
        vehicule.setStatut(dto.statut());
    }

    public VehiculeDTO toDto(Vehicule vehicule) {
        List<Long> equipementIds = vehicule.getEquipements() == null ? List.of()
                : vehicule.getEquipements().stream().map(Equipement::getIdEquipement).toList();
        List<Long> maintenanceIds = vehicule.getMaintenances() == null ? List.of()
                : vehicule.getMaintenances().stream().map(Maintenance::getIdMaintenance).toList();
        return new VehiculeDTO(vehicule.getIdVehicule(), vehicule.getImmatriculation(), vehicule.getMarque(),
                vehicule.getModele(), vehicule.getCategorie(), vehicule.getTarifJournalier(), vehicule.getStatut(),
                vehicule.getAgence() == null ? null : vehicule.getAgence().getIdAgence(),
                equipementIds, maintenanceIds);
    }
}
