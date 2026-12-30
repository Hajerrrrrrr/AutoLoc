package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceRequestDTO;

import java.util.List;

public interface IAgenceService {

    AgenceDTO create(AgenceRequestDTO request);

    AgenceDTO findById(Long id);

    List<AgenceDTO> findAll();

    AgenceDTO update(Long id, AgenceRequestDTO request);

    void deleteById(Long id);
}
