package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ConflictException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.VehiculeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final VehiculeMapper vehiculeMapper;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;

    @Override
    @Transactional
    public VehiculeDTO create(VehiculeRequestDTO request) {
        Vehicule entite = vehiculeMapper.toEntity(request);
        entite.setAgence(trouverAgence(request.agenceId()));
        entite.setEquipements(trouverEquipements(request.equipementIds()));
        return vehiculeMapper.toDto(vehiculeRepository.save(entite));
    }

    @Override
    public VehiculeDTO findById(Long id) {
        return vehiculeMapper.toDto(trouverVehicule(id));
    }

    @Override
    public List<VehiculeDTO> findAll() {
        return vehiculeRepository.findAll().stream().map(vehiculeMapper::toDto).toList();
    }

    @Override
    @Transactional
    public VehiculeDTO update(Long id, VehiculeRequestDTO request) {
        Vehicule entite = trouverVehicule(id);
        Agence agence = trouverAgence(request.agenceId());
        List<Equipement> equipements = request.equipementIds() == null
                ? null : trouverEquipements(request.equipementIds());
        vehiculeMapper.updateEntity(entite, request);
        entite.setAgence(agence);
        if (equipements != null) {
            entite.setEquipements(equipements);
        }
        return vehiculeMapper.toDto(vehiculeRepository.saveAndFlush(entite));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }
        vehiculeRepository.deleteById(id);
        vehiculeRepository.flush();
    }

    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = trouverVehicule(idVehicule);
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }
        boolean dejaAffecte = vehicule.getEquipements().stream()
                .anyMatch(e -> e.getIdEquipement().equals(idEquipement));
        if (dejaAffecte) {
            throw new ConflictException("L'équipement " + idEquipement
                    + " est déjà affecté au véhicule " + idVehicule);
        }
        vehicule.getEquipements().add(equipement);
        return vehiculeMapper.toDto(vehiculeRepository.saveAndFlush(vehicule));
    }

    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Véhicule introuvable avec l'immatriculation " + immatriculation));
        if (vehicule.getStatut() == StatutVehicule.LOUE) {
            throw new ConflictException("Le véhicule " + immatriculation
                    + " est actuellement loué : maintenance impossible");
        }
        Maintenance maintenance = new Maintenance();
        maintenance.setDateDebut(LocalDate.now());
        maintenance.setDescription(description);
        maintenance.setVehicule(vehicule);
        maintenanceRepository.save(maintenance);

        vehicule.setStatut(StatutVehicule.MAINTENANCE);
        return vehiculeMapper.toDto(vehiculeRepository.saveAndFlush(vehicule));
    }

    private Agence trouverAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    private List<Equipement> trouverEquipements(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        List<Equipement> trouves = equipementRepository.findAllById(ids);
        if (trouves.size() != ids.size()) {
            Set<Long> trouvesIds = trouves.stream().map(Equipement::getIdEquipement).collect(Collectors.toSet());
            Long manquant = ids.stream().filter(i -> !trouvesIds.contains(i)).findFirst().orElseThrow();
            throw new ResourceNotFoundException("Equipement", manquant);
        }
        return new ArrayList<>(trouves);
    }

    private Vehicule trouverVehicule(Long id) {
        return vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }
}
