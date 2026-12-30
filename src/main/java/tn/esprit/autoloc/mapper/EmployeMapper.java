package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDTO;
import tn.esprit.autoloc.web.dto.EmployeRequestDTO;

@Component
public class EmployeMapper {

    public Employe toEntity(EmployeRequestDTO dto) {
        Employe employe = new Employe();
        updateEntity(employe, dto);
        return employe;
    }

    public void updateEntity(Employe employe, EmployeRequestDTO dto) {
        employe.setNom(dto.nom());
        employe.setPrenom(dto.prenom());
        employe.setRole(dto.role());
    }

    public EmployeDTO toDto(Employe employe) {
        return new EmployeDTO(employe.getIdEmploye(), employe.getNom(), employe.getPrenom(), employe.getRole(),
                employe.getAgence() == null ? null : employe.getAgence().getIdAgence());
    }
}
