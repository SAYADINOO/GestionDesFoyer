package tn.esprim.GestionDesFoyer.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.GestionDesFoyer.entities.*;
import tn.esprim.GestionDesFoyer.repositories.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:foyer-avance;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
@Transactional
class ReservationAvanceeTests {
    @Autowired private IReservationService reservations;
    @Autowired private IChambreService chambres;
    @Autowired private UniversiteRepository universites;
    @Autowired private FoyerRepository foyers;
    @Autowired private BlocRepository blocs;
    @Autowired private ChambreRepository chambreRepository;
    @Autowired private EtudiantRepository etudiants;

    @Test
    void reservationPartageeAnnulationEtRecherche() {
        Universite universite = new Universite();
        universite.setNomUniversite("Université Test");
        universites.save(universite);
        Foyer foyer = new Foyer();
        foyer.setUniversite(universite);
        foyers.save(foyer);
        Bloc bloc = new Bloc();
        bloc.setNomBloc("A");
        bloc.setFoyer(foyer);
        blocs.save(bloc);
        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(101L);
        chambre.setTypeC(TypeChambre.DOUBLE);
        chambre.setBloc(bloc);
        chambreRepository.save(chambre);
        for (long cin = 1; cin <= 3; cin++) {
            Etudiant etudiant = new Etudiant();
            etudiant.setCin(cin);
            etudiants.save(etudiant);
        }

        assertEquals(1, chambres.getChambresNonReserveParNomUniversiteEtTypeChambre(
                "Université Test", TypeChambre.DOUBLE).size());
        Reservation premiere = reservations.ajouterReservation(bloc.getIdBloc(), 1);
        assertTrue(premiere.getIdReservation().startsWith("101-A-"));
        assertTrue(premiere.getEstValide());
        reservations.ajouterReservation(bloc.getIdBloc(), 2);
        assertThrows(IllegalStateException.class, () -> reservations.ajouterReservation(bloc.getIdBloc(), 3));
        assertTrue(chambres.getChambresNonReserveParNomUniversiteEtTypeChambre(
                "Université Test", TypeChambre.DOUBLE).isEmpty());
        assertEquals(1, reservations.getReservationParAnneeUniversitaireEtNomUniversite(
                java.sql.Date.valueOf(ReservationServiceImpl.debutAnneeUniversitaire()), "Université Test").size());

        Reservation apresAnnulation = reservations.annulerReservation(1);
        assertTrue(apresAnnulation.getEstValide());
        assertEquals(1, apresAnnulation.getEtudiants().size());
        assertNotNull(apresAnnulation.getChambre());
        Reservation derniere = reservations.annulerReservation(2);
        assertFalse(derniere.getEstValide());
        assertNull(derniere.getChambre());
        assertEquals(1, chambres.getChambresNonReserveParNomUniversiteEtTypeChambre(
                "Université Test", TypeChambre.DOUBLE).size());
    }
}
