package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.AgenceMapper;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceRequestDTO;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final AgenceMapper agenceMapper;

    @Override
    @Transactional
    public AgenceDTO create(AgenceRequestDTO request) {
        Agence entite = agenceMapper.toEntity(request);
        return agenceMapper.toDto(agenceRepository.save(entite));
    }

    @Override
    public AgenceDTO findById(Long id) {
        return agenceMapper.toDto(trouverAgence(id));
    }

    @Override
    public List<AgenceDTO> findAll() {
        return agenceRepository.findAll().stream().map(agenceMapper::toDto).toList();
    }

    @Override
    @Transactional
    public AgenceDTO update(Long id, AgenceRequestDTO request) {
        Agence entite = trouverAgence(id);
        agenceMapper.updateEntity(entite, request);
        return agenceMapper.toDto(agenceRepository.saveAndFlush(entite));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }
        agenceRepository.deleteById(id);
        agenceRepository.flush();
    }

    private Agence trouverAgence(Long id) {
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
}
