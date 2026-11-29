package tn.esprim.GestionDesFoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprim.GestionDesFoyer.entities.Foyer;
import tn.esprim.GestionDesFoyer.services.IFoyerService;
import java.util.List;

@Tag(name = "Gestion Foyer")
@RestController
@AllArgsConstructor
@RequestMapping("/foyer")
public class FoyerRestController {

    private final IFoyerService foyerService;

    @Operation(description = "Récupérer tous les foyers de la base de données")
    @GetMapping("/retrieve-all")
    public List<Foyer> getAll() {
        return foyerService.retrieveAllFoyers();
    }

    @Operation(description = "Récupérer un foyer par son id")
    @GetMapping("/retrieve/{id}")
    public Foyer get(@PathVariable Long id) {
        return foyerService.retrieveFoyer(id);
    }

    @Operation(description = "Ajouter un foyer")
    @PostMapping("/add")
    public Foyer add(@RequestBody Foyer foyer) {
        return foyerService.addFoyer(foyer);
    }

    @Operation(description = "Modifier un foyer")
    @PutMapping("/update")
    public Foyer update(@RequestBody Foyer foyer) {
        return foyerService.updateFoyer(foyer);
    }

    @Operation(description = "Supprimer un foyer par son id")
    @DeleteMapping("/remove/{id}")
    public void remove(@PathVariable Long id) {
        foyerService.removeFoyer(id);
    }

    @Operation(description = "Ajouter un foyer avec ses blocs et l'affecter à une université")
    @PostMapping("/add-foyer-tp-universite/{idUniversite}")
    public Foyer ajouterFoyerEtAffecterAUniversite(@RequestBody Foyer foyer,
                                                   @PathVariable("idUniversite") Long idUniversite) {
        return foyerService.ajouterFoyerEtAffecterAUniversite(foyer, idUniversite);
    }
}