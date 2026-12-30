package tn.esprit.autoloc.service;

import tn.esprit.autoloc.web.dto.ClientDTO;
import tn.esprit.autoloc.web.dto.ClientRequestDTO;

import java.util.List;

public interface IClientService {

    ClientDTO create(ClientRequestDTO request);

    ClientDTO findById(Long id);

    List<ClientDTO> findAll();

    ClientDTO update(Long id, ClientRequestDTO request);

    void deleteById(Long id);
}
