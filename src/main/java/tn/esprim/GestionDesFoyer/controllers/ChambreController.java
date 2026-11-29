package tn.esprim.GestionDesFoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprim.GestionDesFoyer.entities.Chambre;
import tn.esprim.GestionDesFoyer.entities.TypeChambre;
import tn.esprim.GestionDesFoyer.services.IChambreService;
import java.util.List;

@Tag(name = "Gestion Chambre")
@RestController
@AllArgsConstructor
@RequestMapping("/chambre")
public class ChambreController {

    private final IChambreService chambreService;

    @Operation(description = "Récupérer toutes les chambres de la base de données")
    @GetMapping("/retrieve-all")
    public List<Chambre> getAll() {
        return chambreService.retrieveAllChambres();
    }

    @Operation(description = "Récupérer une chambre par son id")
    @GetMapping("/retrieve/{id}")
    public Chambre get(@PathVariable Long id) {
        return chambreService.retrieveChambre(id);
    }

    @Operation(description = "Ajouter une chambre")
    @PostMapping("/add")
    public Chambre add(@RequestBody Chambre chambre) {
        return chambreService.addChambre(chambre);
    }

    @Operation(description = "Modifier une chambre")
    @PutMapping("/update")
    public Chambre update(@RequestBody Chambre chambre) {
        return chambreService.updateChambre(chambre);
    }

    @Operation(description = "Supprimer une chambre par son id")
    @DeleteMapping("/remove/{id}")
    public void remove(@PathVariable Long id) {
        chambreService.removeChambre(id);
    }

    @Operation(description = "Afficher les chambres d'une université par son nom")
    @GetMapping("/par-universite/{nomUniversite}")
    public List<Chambre> getChambresParNomUniversite(@PathVariable("nomUniversite") String nomUniversite) {
        return chambreService.getChambresParNomUniversite(nomUniversite);
    }

    @Operation(description = "Chambres par bloc et type, requête JPQL")
    @GetMapping("/par-bloc-type-jpql/{idBloc}/{typeC}")
    public List<Chambre> getParBlocEtTypeJpql(@PathVariable Long idBloc, @PathVariable TypeChambre typeC) {
        return chambreService.getChambresParBlocEtType(idBloc, typeC);
    }

    @Operation(description = "Chambres par bloc et type, méthode dérivée Spring Data")
    @GetMapping("/par-bloc-type-keywords/{idBloc}/{typeC}")
    public List<Chambre> getParBlocEtTypeKeywords(@PathVariable Long idBloc, @PathVariable TypeChambre typeC) {
        return chambreService.getChambresParBlocEtTypeKeywords(idBloc, typeC);
    }

    @Operation(description = "Chambres libres par université, type et année universitaire actuelle")
    @GetMapping("/non-reservees/{nomUniversite}/{type}")
    public List<Chambre> getNonReservees(@PathVariable String nomUniversite, @PathVariable TypeChambre type) {
        return chambreService.getChambresNonReserveParNomUniversiteEtTypeChambre(nomUniversite, type);
    }

    @Operation(description = "Chambres libres de l'année universitaire actuelle, toutes universités")
    @GetMapping("/non-reservees/annee-actuelle")
    public List<Chambre> getNonReserveesAnneeActuelle() {
        return chambreService.getChambresNonReserveesAnneeUniversitaireActuelle();
    }
}
