package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.dto.EmployeRequestDTO;

import java.util.List;

public interface IEmployeService {

    EmployeDTO create(EmployeRequestDTO request);

    EmployeDTO findById(Long id);

    List<EmployeDTO> findAll();

    EmployeDTO update(Long id, EmployeRequestDTO request);

    void deleteById(Long id);
}
