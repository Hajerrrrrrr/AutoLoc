package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.web.dto.PaiementDTO;
import tn.esprit.autoloc.web.dto.PaiementRequestDTO;

@Component
public class PaiementMapper {

    public Paiement toEntity(PaiementRequestDTO dto) {
        Paiement paiement = new Paiement();
        paiement.setMontant(dto.montant());
        paiement.setDatePaiement(dto.datePaiement());
        paiement.setModePaiement(dto.modePaiement());
        return paiement;
    }

    public PaiementDTO toDto(Paiement paiement) {
        return new PaiementDTO(paiement.getIdPaiement(), paiement.getMontant(), paiement.getDatePaiement(),
                paiement.getModePaiement(),
                paiement.getContrat() == null ? null : paiement.getContrat().getIdContrat());
    }
}
