package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.MaintenanceMapper;
import tn.esprit.autoloc.repository.IMaintenanceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.web.dto.MaintenanceRequestDTO;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaintenanceServiceImpl implements IMaintenanceService {

    private final IMaintenanceRepository maintenanceRepository;
    private final MaintenanceMapper maintenanceMapper;
    private final IVehiculeRepository vehiculeRepository;

    @Override
    @Transactional
    public MaintenanceDTO create(MaintenanceRequestDTO request) {
        validerDates(request.dateDebut(), request.dateFin());
        Maintenance entite = maintenanceMapper.toEntity(request);
        entite.setVehicule(trouverVehicule(request.vehiculeId()));
        return maintenanceMapper.toDto(maintenanceRepository.save(entite));
    }

    @Override
    public MaintenanceDTO findById(Long id) {
        return maintenanceMapper.toDto(trouverMaintenance(id));
    }

    @Override
    public List<MaintenanceDTO> findAll() {
        return maintenanceRepository.findAll().stream().map(maintenanceMapper::toDto).toList();
    }

    @Override
    @Transactional
    public MaintenanceDTO update(Long id, MaintenanceRequestDTO request) {
        Maintenance entite = trouverMaintenance(id);
        validerDates(request.dateDebut(), request.dateFin());
        Vehicule vehicule = trouverVehicule(request.vehiculeId());
        maintenanceMapper.updateEntity(entite, request);
        entite.setVehicule(vehicule);
        return maintenanceMapper.toDto(maintenanceRepository.saveAndFlush(entite));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!maintenanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Maintenance", id);
        }
        maintenanceRepository.deleteById(id);
        maintenanceRepository.flush();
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

    private Maintenance trouverMaintenance(Long id) {
        return maintenanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
    }
}
