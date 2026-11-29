package tn.esprim.GestionDesFoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprim.GestionDesFoyer.entities.Etudiant;
import tn.esprim.GestionDesFoyer.services.IEtudiantService;
import java.util.List;

@Tag(name = "Gestion Etudiant")
@RestController
@AllArgsConstructor
@RequestMapping("/etudiant")
public class EtudiantController {

    private final IEtudiantService etudiantService;

    @Operation(description = "Récupérer tous les étudiants de la base de données")
    @GetMapping("/retrieve-all")
    public List<Etudiant> getAll() {
        return etudiantService.retrieveAllEtudiants();
    }

    @Operation(description = "Récupérer un étudiant par son id")
    @GetMapping("/retrieve/{id}")
    public Etudiant get(@PathVariable Long id) {
        return etudiantService.retrieveEtudiant(id);
    }

    @Operation(description = "Ajouter un étudiant")
    @PostMapping("/add")
    public Etudiant add(@RequestBody Etudiant etudiant) {
        return etudiantService.addEtudiant(etudiant);
    }

    @Operation(description = "Ajouter plusieurs étudiants")
    @PostMapping("/add-list")
    public List<Etudiant> addList(@RequestBody List<Etudiant> etudiants) {
        return etudiantService.addEtudiants(etudiants);
    }

    @Operation(description = "Modifier un étudiant")
    @PutMapping("/update")
    public Etudiant update(@RequestBody Etudiant etudiant) {
        return etudiantService.updateEtudiant(etudiant);
    }

    @Operation(description = "Supprimer un étudiant par son id")
    @DeleteMapping("/remove/{id}")
    public void remove(@PathVariable Long id) {
        etudiantService.removeEtudiant(id);
    }
}
