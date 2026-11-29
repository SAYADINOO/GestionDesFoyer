package tn.esprim.GestionDesFoyer.services;

import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tn.esprim.GestionDesFoyer.entities.Chambre;

import java.util.List;

@Component
@AllArgsConstructor
public class ChambreScheduler {
    private static final Logger logger = LoggerFactory.getLogger(ChambreScheduler.class);
    private final IChambreService chambreService;

    @Scheduled(cron = "${foyer.scheduler.cron:0 0 8 * * *}")
    public void afficherChambresNonReservees() {
        List<Chambre> chambres = chambreService.getChambresNonReserveesAnneeUniversitaireActuelle();
        logger.info("Chambres non réservées pour l'année universitaire actuelle : {}",
                chambres.stream().map(chambre -> "id=" + chambre.getIdChambre()
                        + ", numéro=" + chambre.getNumeroChambre()
                        + ", type=" + chambre.getTypeC()).toList());
    }
}
