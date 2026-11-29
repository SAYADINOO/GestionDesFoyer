package tn.esprim.GestionDesFoyer.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprim.GestionDesFoyer.entities.Chambre;
import tn.esprim.GestionDesFoyer.entities.TypeChambre;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface ChambreRepository extends JpaRepository<Chambre, Long> {
    List<Chambre> findByNumeroChambreIn(List<Long> numeroChambres);

    List<Chambre> findByBlocIdBlocAndTypeC(Long idBloc, TypeChambre typeC);

    @Query("SELECT c FROM Chambre c WHERE c.bloc.idBloc = :idBloc AND c.typeC = :typeC")
    List<Chambre> findByBlocAndTypeJpql(@Param("idBloc") Long idBloc, @Param("typeC") TypeChambre typeC);

    List<Chambre> findByBlocFoyerUniversiteNomUniversite(String nomUniversite);

    @Query("SELECT c " +
    "FROM Chambre c " +
            "WHERE c.bloc.foyer.universite.nomUniversite = :nom")
    List<Chambre> trouverChambresParNomUniversite(@Param("nom") String nomUniversite);
}
