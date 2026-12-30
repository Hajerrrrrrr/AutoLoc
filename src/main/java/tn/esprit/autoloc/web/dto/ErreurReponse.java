package tn.esprit.autoloc.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErreurReponse(
        int statut,
        String message,
        String horodatage,
        Map<String, String> erreurs
) {
}
