package tn.esprim.GestionDesFoyer.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.GestionDesFoyer.entities.Chambre;
import tn.esprim.GestionDesFoyer.entities.Reservation;
import tn.esprim.GestionDesFoyer.entities.TypeChambre;
import tn.esprim.GestionDesFoyer.repositories.ChambreRepository;
import tn.esprim.GestionDesFoyer.repositories.ReservationRepository;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Service
@AllArgsConstructor
public class ChambreServiceImpl implements IChambreService {

    private final ChambreRepository chambreRepository;
    private final ReservationRepository reservationRepository;

    @Override
    public List<Chambre> retrieveAllChambres() {
        return chambreRepository.findAll();
    }

    @Override
    public Chambre retrieveChambre(Long id) {
        return chambreRepository.findById(id).orElse(null);
    }

    @Override
    public Chambre addChambre(Chambre chambre) {
        return chambreRepository.save(chambre);
    }

    @Override
    public Chambre updateChambre(Chambre chambre) {
        return chambreRepository.save(chambre);
    }

    @Override
    public void removeChambre(Long id) {
        chambreRepository.deleteById(id);
    }
    @Override
    public List<Chambre> getChambresParNomUniversite(String nomUniversite) {
        return chambreRepository.trouverChambresParNomUniversite(nomUniversite);
    }

    @Override
    public List<Chambre> getChambresParBlocEtType(Long idBloc, TypeChambre typeC) {
        return chambreRepository.findByBlocAndTypeJpql(idBloc, typeC);
    }

    @Override
    public List<Chambre> getChambresParBlocEtTypeKeywords(Long idBloc, TypeChambre typeC) {
        return chambreRepository.findByBlocIdBlocAndTypeC(idBloc, typeC);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            String nomUniversite, TypeChambre typeC) {
        Date debut = asDate(debutAnneeUniversitaire());
        return chambreRepository.findByBlocFoyerUniversiteNomUniversite(nomUniversite).stream()
                .filter(chambre -> chambre.getTypeC() == typeC)
                .filter(chambre -> placesOccupees(chambre, debut) == 0)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresNonReserveesAnneeUniversitaireActuelle() {
        Date debut = asDate(debutAnneeUniversitaire());
        return chambreRepository.findAll().stream()
                .filter(chambre -> placesOccupees(chambre, debut) == 0)
                .toList();
    }

    private int placesOccupees(Chambre chambre, Date debutAnnee) {
        Set<Reservation> chambreReservations = chambre.getReservations();
        if (chambreReservations == null || chambreReservations.isEmpty()) {
            return 0;
        }
        return chambreReservations.stream()
                .filter(reservation -> Boolean.TRUE.equals(reservation.getEstValide()))
                .filter(reservation -> reservation.getAnneeUniversitaire() != null
                        && reservation.getAnneeUniversitaire().equals(debutAnnee))
                .mapToInt(reservation -> reservation.getEtudiants() == null ? 0 : reservation.getEtudiants().size())
                .sum();
    }

    private LocalDate debutAnneeUniversitaire() {
        LocalDate today = LocalDate.now();
        int startYear = today.getMonthValue() >= 9 ? today.getYear() : today.getYear() - 1;
        return LocalDate.of(startYear, 9, 1);
    }

    private Date asDate(LocalDate date) {
        return Date.from(date.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
