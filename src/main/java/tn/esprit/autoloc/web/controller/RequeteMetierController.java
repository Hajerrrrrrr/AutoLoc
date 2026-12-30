package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.service.IRequeteMetierService;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.ChiffreAffairesAgenceDTO;
import tn.esprit.autoloc.web.dto.ContratDTO;
import tn.esprit.autoloc.web.dto.ReservationResponseDTO;
import tn.esprit.autoloc.web.dto.TopClientDTO;
import tn.esprit.autoloc.web.dto.VehiculeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Exposition des requêtes métier (aucune logique ici : tout est délégué au service). */
@Tag(name = "Requêtes métier", description = "Requêtes keyword et requêtes JPQL (@Query)")
@RestController
@RequestMapping("/requetes")
@RequiredArgsConstructor
public class RequeteMetierController {

    private final IRequeteMetierService requeteMetierService;

    // ============================================================ Keyword queries

    @Operation(summary = "[Keyword 1] Contrats d'un client (nom et prénom)")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste des contrats (éventuellement vide)"),
            @ApiResponse(responseCode = "400", description = "Paramètre manquant")})
    @GetMapping("/contrats/par-client")
    public List<ContratDTO> contratsDuClient(
            @Parameter(description = "Nom du client") @RequestParam String nom,
            @Parameter(description = "Prénom du client") @RequestParam String prenom) {
        return requeteMetierService.contratsDuClient(nom, prenom);
    }

    @Operation(summary = "[Keyword 2] Réservations d'un client pour un véhicule, date de fin entre deux dates (fin décroissante)")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste des réservations"),
            @ApiResponse(responseCode = "400", description = "Paramètre manquant ou dates incohérentes")})
    @GetMapping("/reservations/par-client-vehicule")
    public List<ReservationResponseDTO> reservationsDuClientPourVehicule(
            @RequestParam Long clientId,
            @RequestParam Long vehiculeId,
            @Parameter(description = "Format AAAA-MM-JJ") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @Parameter(description = "Format AAAA-MM-JJ") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return requeteMetierService.reservationsDuClientPourVehicule(clientId, vehiculeId, debut, fin);
    }

    @Operation(summary = "[Keyword 3] Agences ayant un contrat de montant supérieur à une valeur")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste des agences"),
            @ApiResponse(responseCode = "400", description = "Montant manquant ou invalide")})
    @GetMapping("/agences/contrat-superieur-a")
    public List<AgenceDTO> agencesAvecContratSuperieurA(@RequestParam BigDecimal montant) {
        return requeteMetierService.agencesAvecContratSuperieurA(montant);
    }

    // ============================================================ JPQL (@Query)

    @Operation(summary = "[JPQL 1] Véhicules disponibles (ville, catégorie, période) sans réservation chevauchante")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste des véhicules disponibles"),
            @ApiResponse(responseCode = "400", description = "Paramètre manquant, catégorie inconnue ou dates incohérentes")})
    @GetMapping("/vehicules/disponibles")
    public List<VehiculeDTO> vehiculesDisponibles(
            @RequestParam String ville,
            @RequestParam CategorieVehicule categorie,
            @Parameter(description = "Format AAAA-MM-JJ") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @Parameter(description = "Format AAAA-MM-JJ") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return requeteMetierService.vehiculesDisponibles(ville, categorie, debut, fin);
    }

    @Operation(summary = "[JPQL 2] Chiffre d'affaires par agence")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Somme des montants de contrats par agence")})
    @GetMapping("/agences/chiffre-affaires")
    public List<ChiffreAffairesAgenceDTO> chiffreAffairesParAgence() {
        return requeteMetierService.chiffreAffairesParAgence();
    }

    @Operation(summary = "[JPQL 3] Contrats arrivant à échéance sous N heures")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Liste des contrats"),
            @ApiResponse(responseCode = "400", description = "Nombre d'heures invalide")})
    @GetMapping("/contrats/echeance")
    public List<ContratDTO> contratsArrivantAEcheance(
            @Parameter(description = "Horizon en heures (48 par défaut)") @RequestParam(defaultValue = "48") int heures) {
        return requeteMetierService.contratsArrivantAEcheance(heures);
    }

    @Operation(summary = "[JPQL 4] Top 5 des clients par nombre de réservations")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Au plus 5 clients")})
    @GetMapping("/clients/top5")
    public List<TopClientDTO> top5Clients() {
        return requeteMetierService.top5ClientsParReservations();
    }
}
