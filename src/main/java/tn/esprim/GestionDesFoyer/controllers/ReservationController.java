package tn.esprim.GestionDesFoyer.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import tn.esprim.GestionDesFoyer.entities.Reservation;
import tn.esprim.GestionDesFoyer.services.IReservationService;
import java.util.Date;
import java.util.List;

@Tag(name = "Gestion Reservation")
@RestController
@AllArgsConstructor
@RequestMapping("/reservation")
public class ReservationController {

    private final IReservationService reservationService;

    @Operation(description = "Récupérer toutes les réservations de la base de données")
    @GetMapping("/retrieve-all")
    public List<Reservation> getAll() {
        return reservationService.retrieveAllReservations();
    }

    @Operation(description = "Récupérer une réservation par son id")
    @GetMapping("/retrieve/{id}")
    public Reservation get(@PathVariable String id) {
        return reservationService.retrieveReservation(id);
    }

    @Operation(description = "Ajouter une réservation")
    @PostMapping("/add")
    public Reservation add(@RequestBody Reservation reservation) {
        return reservationService.addReservation(reservation);
    }

    @Operation(description = "Modifier une réservation")
    @PutMapping("/update")
    public Reservation update(@RequestBody Reservation reservation) {
        return reservationService.updateReservation(reservation);
    }

    @Operation(description = "Supprimer une réservation par son id")
    @DeleteMapping("/remove/{id}")
    public void remove(@PathVariable String id) {
        reservationService.removeReservation(id);
    }

    @Operation(description = "Créer une réservation pour un étudiant dans un bloc")
    @PostMapping("/ajouter/{idBloc}/{cinEtudiant}")
    public Reservation ajouterReservation(@PathVariable long idBloc, @PathVariable long cinEtudiant) {
        return reservationService.ajouterReservation(idBloc, cinEtudiant);
    }

    @Operation(description = "Annuler la réservation active d'un étudiant selon son CIN")
    @PutMapping("/annuler/{cinEtudiant}")
    public Reservation annulerReservation(@PathVariable long cinEtudiant) {
        return reservationService.annulerReservation(cinEtudiant);
    }

    @Operation(description = "Réservations d'une année universitaire pour une université")
    @GetMapping("/par-annee-universite")
    public List<Reservation> getParAnneeEtUniversite(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date anneeUniversite,
                                                     @RequestParam String nomUniversite) {
        return reservationService.getReservationParAnneeUniversitaireEtNomUniversite(
                anneeUniversite, nomUniversite);
    }
}
