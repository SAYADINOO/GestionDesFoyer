package tn.esprim.GestionDesFoyer.services;

import tn.esprim.GestionDesFoyer.entities.Chambre;
import tn.esprim.GestionDesFoyer.entities.Reservation;
import tn.esprim.GestionDesFoyer.entities.TypeChambre;

import java.util.Date;
import java.util.Set;

final class GestionCapaciteChambre {
    private GestionCapaciteChambre() {
    }

    static int capaciteMaximale(TypeChambre typeChambre) {
        if (typeChambre == null) {
            return 0;
        }
        return switch (typeChambre) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case TRIPLE -> 3;
        };
    }

    static int placesOccupees(Chambre chambre, Date debutAnneeUniversitaire) {
        Set<Reservation> reservations = chambre.getReservations();
        if (reservations == null || reservations.isEmpty()) {
            return 0;
        }
        return reservations.stream()
                .filter(reservation -> Boolean.TRUE.equals(reservation.getEstValide()))
                .filter(reservation -> reservation.getAnneeUniversitaire() != null
                        && new java.sql.Date(debutAnneeUniversitaire.getTime()).toLocalDate().equals(
                        new java.sql.Date(reservation.getAnneeUniversitaire().getTime()).toLocalDate()))
                .mapToInt(reservation -> reservation.getEtudiants() == null
                        ? 0 : reservation.getEtudiants().size())
                .sum();
    }

    static int placesDisponibles(Chambre chambre, Date debutAnneeUniversitaire) {
        return Math.max(0, capaciteMaximale(chambre.getTypeC())
                - placesOccupees(chambre, debutAnneeUniversitaire));
    }
}
