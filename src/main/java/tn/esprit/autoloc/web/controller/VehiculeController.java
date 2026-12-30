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
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.AffectationMaintenanceRequestDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;
import tn.esprit.autoloc.web.dto.VehiculeRequestDTO;

import java.util.List;

@Tag(name = "Véhicules", description = "Gestion du parc de véhicules")
@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @Operation(summary = "Lister les véhicules")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des véhicules (éventuellement vide)")
    })
    @GetMapping
    public List<VehiculeDTO> findAll() {
        return vehiculeService.findAll();
    }

    @Operation(summary = "Consulter un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule trouvé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    })
    @GetMapping("/{id}")
    public VehiculeDTO findById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @Operation(summary = "Créer un véhicule", description = "L'identifiant est généré par la base : il ne figure pas dans le corps.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Véhicule créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ dans « erreurs »)"),
            @ApiResponse(responseCode = "404", description = "Référence introuvable (agenceId, equipementIds)"),
            @ApiResponse(responseCode = "409", description = "Immatriculation déjà utilisée")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDTO create(@Valid @RequestBody VehiculeRequestDTO request) {
        return vehiculeService.create(request);
    }

    @Operation(summary = "Modifier un véhicule", description = "Remplace les attributs. Un champ optionnel absent laisse la valeur actuelle inchangée.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Véhicule modifié"),
            @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ dans « erreurs »)"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable ou référence introuvable (agenceId, equipementIds)"),
            @ApiResponse(responseCode = "409", description = "Immatriculation déjà utilisée")
    })
    @PutMapping("/{id}")
    public VehiculeDTO update(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id,
                        @Valid @RequestBody VehiculeRequestDTO request) {
        return vehiculeService.update(id, request);
    }

    @Operation(summary = "Supprimer un véhicule")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Véhicule supprimé, aucun contenu renvoyé"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "409", description = "Suppression impossible : enregistrement encore référencé")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant du véhicule") @PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    @Operation(summary = "Affecter un équipement à un véhicule", description = "Ajoute l'équipement à la liste du véhicule.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Équipement affecté, véhicule mis à jour"),
            @ApiResponse(responseCode = "404", description = "Véhicule ou équipement introuvable"),
            @ApiResponse(responseCode = "409", description = "Équipement déjà affecté à ce véhicule")
    })
    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(@Parameter(description = "Identifiant du véhicule") @PathVariable Long idVehicule,
                                                   @Parameter(description = "Identifiant de l'équipement") @PathVariable Long idEquipement) {
        return vehiculeService.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @Operation(summary = "Affecter une maintenance à un véhicule",
            description = "Ouvre une maintenance (début : aujourd'hui) sur le véhicule d'immatriculation donnée et le passe au statut MAINTENANCE.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Maintenance créée, véhicule mis à jour"),
            @ApiResponse(responseCode = "400", description = "Données invalides (détail par champ dans « erreurs »)"),
            @ApiResponse(responseCode = "404", description = "Véhicule introuvable"),
            @ApiResponse(responseCode = "409", description = "Véhicule actuellement loué")
    })
    @PostMapping("/maintenances")
    public VehiculeDTO affecterMaintenanceAvehicule(@Valid @RequestBody AffectationMaintenanceRequestDTO request) {
        return vehiculeService.affecterMaintenanceAvehicule(request.description(), request.immatriculation());
    }
}
