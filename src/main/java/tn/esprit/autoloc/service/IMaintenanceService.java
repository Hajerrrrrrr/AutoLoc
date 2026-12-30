package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.MaintenanceDTO;
import tn.esprit.autoloc.web.dto.MaintenanceRequestDTO;

import java.util.List;

public interface IMaintenanceService {

    MaintenanceDTO create(MaintenanceRequestDTO request);

    MaintenanceDTO findById(Long id);

    List<MaintenanceDTO> findAll();

    MaintenanceDTO update(Long id, MaintenanceRequestDTO request);

    void deleteById(Long id);
}
