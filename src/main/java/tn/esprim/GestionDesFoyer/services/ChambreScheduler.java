package tn.esprim.GestionDesFoyer.services;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.GestionDesFoyer.entities.Bloc;
import tn.esprim.GestionDesFoyer.entities.Chambre;
import tn.esprim.GestionDesFoyer.entities.TypeChambre;
import tn.esprim.GestionDesFoyer.repositories.BlocRepository;
import tn.esprim.GestionDesFoyer.repositories.ChambreRepository;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

@Component
@AllArgsConstructor
public class ChambreScheduler {
    private static final Logger logger = LoggerFactory.getLogger(ChambreScheduler.class);
    private final IChambreService chambreService;
    private final ChambreRepository chambreRepository;
    private final BlocRepository blocRepository;

    @Scheduled(cron = "${foyer.scheduler.cron:0 0 8 * * *}")
    public void afficherChambresNonReservees() {
        List<Chambre> chambres = chambreService.getChambresNonReserveesAnneeUniversitaireActuelle();
        logger.info("Chambres non réservées pour l'année universitaire actuelle : {}",
                chambres.stream().map(chambre -> "id=" + chambre.getIdChambre()
                        + ", numéro=" + chambre.getNumeroChambre()
                        + ", type=" + chambre.getTypeC()).toList());
    }

    @Scheduled(fixedRate = 60_000)
    @Transactional(readOnly = true)
    public void listeChambresParBloc() {
        List<Bloc> blocs = blocRepository.findAll();
        if (blocs.isEmpty()) {
            logger.info("Aucun bloc trouvé pour afficher les chambres.");
            return;
        }
        for (Bloc bloc : blocs) {
            logger.info("Bloc => {} ayant une capacité {}", bloc.getNomBloc(), bloc.getCapaciteBloc());
            if (bloc.getChambres() == null || bloc.getChambres().isEmpty()) {
                logger.info("Pas de chambre disponible dans ce bloc");
            } else {
                logger.info("La liste des chambres pour ce bloc :");
                bloc.getChambres().stream()
                        .sorted(Comparator.comparing(Chambre::getNumeroChambre))
                        .forEach(chambre -> logger.info("NumChambre: {} type: {}",
                                chambre.getNumeroChambre(), chambre.getTypeC()));
            }
            logger.info("***************************");
        }
    }

    @Scheduled(fixedRate = 300_000)
    @Transactional(readOnly = true)
    public void pourcentageChambreParTypeChambre() {
        List<Chambre> chambres = chambreRepository.findAll();
        int total = chambres.size();
        logger.info("Nombre total des chambres : {}", total);

        for (TypeChambre type : TypeChambre.values()) {
            long nombreParType = chambres.stream().filter(chambre -> chambre.getTypeC() == type).count();
            double pourcentage = total == 0 ? 0.0 : nombreParType * 100.0 / total;
            logger.info("Le pourcentage des chambres pour le type {} est égale à {}",
                    type, String.format(Locale.ROOT, "%.1f", pourcentage));
        }
    }

    @Scheduled(fixedRate = 300_000)
    @Transactional(readOnly = true)
    public void nbPlacesDisponibleParChambreAnneeEnCours() {
        Date debutAnneeUniversitaire = ReservationServiceImpl.asDate(
                ReservationServiceImpl.debutAnneeUniversitaire());

        List<Chambre> chambres = chambreRepository.findAll();
        if (chambres.isEmpty()) {
            logger.info("Aucune chambre trouvée pour calculer les places disponibles.");
            return;
        }
        for (Chambre chambre : chambres) {
            int placesDisponibles = GestionCapaciteChambre.placesDisponibles(chambre, debutAnneeUniversitaire);
            if (placesDisponibles == 0) {
                logger.info("La chambre {} {} est complète", chambre.getTypeC(), chambre.getNumeroChambre());
            } else {
                logger.info("Le nombre de place disponible pour la chambre {} {} est {}",
                        chambre.getTypeC(), chambre.getNumeroChambre(), placesDisponibles);
            }
        }
    }
}
