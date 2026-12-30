package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.EquipementDTO;
import tn.esprit.autoloc.web.dto.EquipementRequestDTO;

import java.util.List;

public interface IEquipementService {

    EquipementDTO create(EquipementRequestDTO request);

    EquipementDTO findById(Long id);

    List<EquipementDTO> findAll();

    EquipementDTO update(Long id, EquipementRequestDTO request);

    void deleteById(Long id);
}
