package tn.esprim.GestionDesFoyer.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;
import tn.esprim.GestionDesFoyer.entities.Chambre;
import tn.esprim.GestionDesFoyer.entities.Bloc;
import tn.esprim.GestionDesFoyer.entities.Etudiant;
import tn.esprim.GestionDesFoyer.entities.Reservation;
import tn.esprim.GestionDesFoyer.entities.TypeChambre;
import tn.esprim.GestionDesFoyer.repositories.BlocRepository;
import tn.esprim.GestionDesFoyer.repositories.ChambreRepository;
import tn.esprim.GestionDesFoyer.repositories.EtudiantRepository;
import tn.esprim.GestionDesFoyer.repositories.ReservationRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.LinkedHashSet;

@Service
@AllArgsConstructor
public class ReservationServiceImpl implements IReservationService {

    private final ReservationRepository reservationRepository;
    private final BlocRepository blocRepository;
    private final ChambreRepository chambreRepository;
    private final EtudiantRepository etudiantRepository;

    @Override
    public List<Reservation> retrieveAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation retrieveReservation(String id) {
        return reservationRepository.findById(id).orElse(null);
    }

    @Override
    public Reservation addReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation updateReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Override
    public void removeReservation(String id) {
        reservationRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Reservation ajouterReservation(long idBloc, long cinEtudiant) {
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new EntityNotFoundException("Bloc introuvable : " + idBloc));
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant)
                .orElseThrow(() -> new EntityNotFoundException("Étudiant introuvable, CIN : " + cinEtudiant));
        if (reservationRepository.findFirstByEtudiantsCinAndEstValideTrue(cinEtudiant).isPresent()) {
            throw new IllegalStateException("Cet étudiant possède déjà une réservation active.");
        }

        LocalDate debutAnneeUniversitaire = debutAnneeUniversitaire();
        Date dateAnneeUniversitaire = asDate(debutAnneeUniversitaire);
        List<Chambre> chambres = chambreRepository.findByBlocIdBlocAndTypeC(idBloc, TypeChambre.SIMPLE);
        chambres.addAll(chambreRepository.findByBlocIdBlocAndTypeC(idBloc, TypeChambre.DOUBLE));
        chambres.addAll(chambreRepository.findByBlocIdBlocAndTypeC(idBloc, TypeChambre.TRIPLE));

        for (Chambre chambre : chambres) {
            int capaciteChambre = switch (chambre.getTypeC()) {
                case SIMPLE -> 1;
                case DOUBLE -> 2;
                case TRIPLE -> 3;
            };
            String idReservation = chambre.getNumeroChambre() + "-" + bloc.getNomBloc() + "-"
                    + debutAnneeUniversitaire.getYear() + "-" + (debutAnneeUniversitaire.getYear() + 1);
            Reservation reservation = reservationRepository.findById(idReservation).orElse(null);
            int occupants = reservation != null && Boolean.TRUE.equals(reservation.getEstValide())
                    ? reservation.getEtudiants().size() : 0;
            if (occupants >= capaciteChambre) {
                continue;
            }
            if (reservation == null || !Boolean.TRUE.equals(reservation.getEstValide())) {
                reservation = new Reservation();
                reservation.setIdReservation(idReservation);
                reservation.setAnneeUniversitaire(dateAnneeUniversitaire);
                reservation.setEstValide(true);
                reservation.setEtudiants(new LinkedHashSet<>());
                reservation.setChambre(chambre);
            }
            if (reservation.getEtudiants() == null) {
                reservation.setEtudiants(new LinkedHashSet<>());
            }
            reservation.getEtudiants().add(etudiant);
            if (etudiant.getReservations() == null) {
                etudiant.setReservations(new LinkedHashSet<>());
            }
            etudiant.getReservations().add(reservation);
            chambre.setReservations(chambre.getReservations() == null
                    ? new LinkedHashSet<>() : chambre.getReservations());
            chambre.getReservations().add(reservation);
            return reservationRepository.save(reservation);
        }
        throw new IllegalStateException("Aucune place disponible dans les chambres du bloc " + idBloc + ".");
    }

    @Override
    @Transactional
    public Reservation annulerReservation(long cinEtudiant) {
        Reservation reservation = reservationRepository.findFirstByEtudiantsCinAndEstValideTrue(cinEtudiant)
                .orElseThrow(() -> new EntityNotFoundException("Aucune réservation active pour le CIN " + cinEtudiant));
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant)
                .orElseThrow(() -> new EntityNotFoundException("Étudiant introuvable, CIN : " + cinEtudiant));
        reservation.setEstValide(false);
        if (reservation.getEtudiants() != null) {
            reservation.getEtudiants().remove(etudiant);
        }
        if (etudiant.getReservations() != null) {
            etudiant.getReservations().remove(reservation);
        }
        reservation.setChambre(null);
        etudiantRepository.save(etudiant);
        return reservationRepository.save(reservation);
    }

    @Override
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            Date anneeUniversite, String nomUniversite) {
        return reservationRepository.findByAnneeUniversitaireAndChambreBlocFoyerUniversiteNomUniversite(
                anneeUniversite, nomUniversite);
    }

    static LocalDate debutAnneeUniversitaire() {
        LocalDate today = LocalDate.now();
        int startYear = today.getMonthValue() >= 9 ? today.getYear() : today.getYear() - 1;
        return LocalDate.of(startYear, 9, 1);
    }

    static Date asDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
