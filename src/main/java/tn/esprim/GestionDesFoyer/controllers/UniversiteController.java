package tn.esprim.GestionDesFoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprim.GestionDesFoyer.entities.Universite;
import tn.esprim.GestionDesFoyer.services.IUniversiteService;
import java.util.List;

@Tag(name = "Gestion Universite")
@RestController
@AllArgsConstructor
@RequestMapping("/universite")
public class UniversiteController {

    private final IUniversiteService universiteService;

    @Operation(description = "Récupérer toutes les universités de la base de données")
    @GetMapping("/retrieve-all")
    public List<Universite> getAll() {
        return universiteService.retrieveAllUniversites();
    }

    @Operation(description = "Récupérer une université par son id")
    @GetMapping("/retrieve/{id}")
    public Universite get(@PathVariable Long id) {
        return universiteService.retrieveUniversite(id);
    }

    @Operation(description = "Ajouter une université")
    @PostMapping("/add")
    public Universite add(@RequestBody Universite universite) {
        return universiteService.addUniversite(universite);
    }

    @Operation(description = "Modifier une université")
    @PutMapping("/update")
    public Universite update(@RequestBody Universite universite) {
        return universiteService.updateUniversite(universite);
    }

    @Operation(description = "Supprimer une université par son id")
    @DeleteMapping("/remove/{id}")
    public void remove(@PathVariable Long id) {
        universiteService.removeUniversite(id);
    }

    @Operation(description = "Affecter un foyer à une université")
    @PostMapping("/affecterFoyer/{idFoyer}/{nomUniversite}")
    public Universite affecterFoyerAUniversite(@PathVariable("idFoyer") Long idFoyer,
                                               @PathVariable("nomUniversite") String nomUniversite) {
        return universiteService.affecterFoyerAUniversite(idFoyer, nomUniversite);
    }

    @Operation(description = "Désaffecter le foyer d'une université")
    @PutMapping("/desaffecterFoyer/{idUniversite}")
    public Universite desaffecterFoyerAUniversite(@PathVariable("idUniversite") Long idUniversite) {
        return universiteService.desaffecterFoyerAUniversite(idUniversite);
    }
}