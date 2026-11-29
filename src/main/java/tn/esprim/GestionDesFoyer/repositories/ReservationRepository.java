package tn.esprim.GestionDesFoyer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprim.GestionDesFoyer.entities.Reservation;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, String> {
    List<Reservation> findByAnneeUniversitaireAndEstValideTrue(Date anneeUniversitaire);

    List<Reservation> findByAnneeUniversitaireAndChambreBlocFoyerUniversiteNomUniversite(
            Date anneeUniversitaire, String nomUniversite);

    Optional<Reservation> findFirstByEtudiantsCinAndEstValideTrue(Long cin);
}
