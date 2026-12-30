package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.EmployeMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEmployeRepository;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.dto.EmployeRequestDTO;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeServiceImpl implements IEmployeService {

    private final IEmployeRepository employeRepository;
    private final EmployeMapper employeMapper;
    private final IAgenceRepository agenceRepository;

    @Override
    @Transactional
    public EmployeDTO create(EmployeRequestDTO request) {
        Employe entite = employeMapper.toEntity(request);
        entite.setAgence(trouverAgence(request.agenceId()));
        return employeMapper.toDto(employeRepository.save(entite));
    }

    @Override
    public EmployeDTO findById(Long id) {
        return employeMapper.toDto(trouverEmploye(id));
    }

    @Override
    public List<EmployeDTO> findAll() {
        return employeRepository.findAll().stream().map(employeMapper::toDto).toList();
    }

    @Override
    @Transactional
    public EmployeDTO update(Long id, EmployeRequestDTO request) {
        Employe entite = trouverEmploye(id);
        Agence agence = trouverAgence(request.agenceId());
        employeMapper.updateEntity(entite, request);
        entite.setAgence(agence);
        return employeMapper.toDto(employeRepository.saveAndFlush(entite));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!employeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employe", id);
        }
        employeRepository.deleteById(id);
        employeRepository.flush();
    }

    private Agence trouverAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    private Employe trouverEmploye(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }
}
