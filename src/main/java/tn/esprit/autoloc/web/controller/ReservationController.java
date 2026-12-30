package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.AffectationClientRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationRequestDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.ReservationWithContratRequestDTO;

import java.util.List;

@Tag(name = "Réservations", description = "Gestion des réservations")
@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final IReservationService reservationService;

    @Operation(summary = "Lister les réservations")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des réservations (éventuellement vide)")
    })
    @GetMapping
    public List<ReservationResponseDTO> findAll() {
        return reservationService.findAll();
    }

    @Operation(summary = "Consulter une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation trouvée"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable")
    })
    @GetMapping("/{id}")
    public ReservationResponseDTO findById(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
        return reservationService.findById(id);
    }

    @Operation(summary = "Créer une réservation", description = "L'identifiant est généré par la base : il ne figure pas dans le corps.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation créée"),
            @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ dans « erreurs »)"),
            @ApiResponse(responseCode = "404", description = "Référence introuvable (vehiculeId, clientId)")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO create(@Valid @RequestBody ReservationRequestDTO request) {
        return reservationService.create(request);
    }

    @Operation(summary = "Modifier une réservation", description = "Remplace les attributs. Un champ optionnel absent laisse la valeur actuelle inchangée.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Réservation modifiée"),
            @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ dans « erreurs »)"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable ou référence introuvable (vehiculeId, clientId)")
    })
    @PutMapping("/{id}")
    public ReservationResponseDTO update(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id,
                        @Valid @RequestBody ReservationRequestDTO request) {
        return reservationService.update(id, request);
    }

    @Operation(summary = "Supprimer une réservation")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Réservation supprimée, aucun contenu renvoyé"),
            @ApiResponse(responseCode = "404", description = "Réservation introuvable"),
            @ApiResponse(responseCode = "409", description = "Suppression impossible : enregistrement encore référencé")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant de la réservation") @PathVariable Long id) {
        reservationService.deleteById(id);
    }

    @Operation(summary = "Affecter une réservation à un client", description = "Le client est identifié par son nom et son prénom.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Client affecté, réservation mise à jour"),
            @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ dans « erreurs »)"),
            @ApiResponse(responseCode = "404", description = "Réservation ou client introuvable"),
            @ApiResponse(responseCode = "409", description = "Plusieurs clients portent ce nom et ce prénom")
    })
    @PutMapping("/{idReservation}/client")
    public ReservationResponseDTO affecterReservationAClient(@Parameter(description = "Identifiant de la réservation") @PathVariable Long idReservation,
                                                             @Valid @RequestBody AffectationClientRequestDTO request) {
        return reservationService.affecterReservationAClient(idReservation, request.nom(), request.prenom());
    }

    @Operation(summary = "Créer une réservation et son contrat", description = "Une seule transaction : la réservation (statut CONFIRMEE) et son contrat. Montant calculé si absent (tarif x nombre de jours).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Réservation et contrat créés"),
            @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ dans « erreurs »)"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou client introuvable")
    })
    @PostMapping("/avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(@Valid @RequestBody ReservationWithContratRequestDTO request) {
        return reservationService.creerReservationEtContratAssocie(request);
    }
}
