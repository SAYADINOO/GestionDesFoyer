package tn.esprim.GestionDesFoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprim.GestionDesFoyer.entities.Bloc;
import tn.esprim.GestionDesFoyer.services.IBlocService;
import java.util.List;

@Tag(name = "Gestion Bloc")
@RestController
@AllArgsConstructor
@RequestMapping("/bloc")
public class BlocController {

    private final IBlocService blocService;

    @Operation(description = "Récupérer tous les blocs de la base de données")
    @GetMapping("/retrieve-all")
    public List<Bloc> getAll() {
        return blocService.retrieveAllBlocs();
    }

    @Operation(description = "Récupérer un bloc par son id")
    @GetMapping("/retrieve/{id}")
    public Bloc get(@PathVariable Long id) {
        return blocService.retrieveBloc(id);
    }

    @Operation(description = "Ajouter un bloc")
    @PostMapping("/add")
    public Bloc add(@RequestBody Bloc bloc) {
        return blocService.addBloc(bloc);
    }

    @Operation(description = "Modifier un bloc")
    @PutMapping("/update")
    public Bloc update(@RequestBody Bloc bloc) {
        return blocService.updateBloc(bloc);
    }

    @Operation(description = "Supprimer un bloc par son id")
    @DeleteMapping("/remove/{id}")
    public void remove(@PathVariable Long id) {
        blocService.removeBloc(id);
    }
    @Operation(description = "Affecter une liste de chambres (par numéro) à un bloc")
    @PutMapping("/affecterChambres/{idBloc}")
    public Bloc affecterChambresABloc(@PathVariable("idBloc") Long idBloc,
                                      @RequestBody List<Long> numChambres) {
        return blocService.affecterChambresABloc(numChambres, idBloc);
    }
}