package tn.esprim.GestionDesFoyer.services;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprim.GestionDesFoyer.entities.Foyer;
import tn.esprim.GestionDesFoyer.entities.Universite;
import tn.esprim.GestionDesFoyer.repositories.FoyerRepository;
import tn.esprim.GestionDesFoyer.repositories.UniversiteRepository;
import java.util.List;


@Service
@AllArgsConstructor
public class UniversiteServiceImpl implements IUniversiteService {

    private final UniversiteRepository universiteRepository;
    private final FoyerRepository foyerRepository;

    @Override
    public List<Universite> retrieveAllUniversites() {
        return universiteRepository.findAll();
    }

    @Override
    public Universite retrieveUniversite(Long id) {
        return universiteRepository.findById(id).orElse(null);
    }

    @Override
    public Universite addUniversite(Universite universite) {
        return universiteRepository.save(universite);
    }

    @Override
    public Universite updateUniversite(Universite universite) {
        return universiteRepository.save(universite);
    }

    @Override
    public void removeUniversite(Long id) {
        universiteRepository.deleteById(id);
    }
    @Override
    @Transactional
    public Universite affecterFoyerAUniversite(Long idFoyer, String nomUniversite) {
        Foyer foyer = foyerRepository.findById(idFoyer)
                .orElseThrow(() -> new EntityNotFoundException("Foyer introuvable : " + idFoyer));

        Universite universite = universiteRepository.findByNomUniversite(nomUniversite)
                .orElseThrow(() -> new EntityNotFoundException("Université introuvable : " + nomUniversite));

        if (foyer.getUniversite() != null) {
            throw new IllegalStateException(
                    "Le foyer " + idFoyer + " est déjà affecté à une université.");
        }
        if (universite.getFoyer() != null) {
            throw new IllegalStateException(
                    "L'université " + nomUniversite + " a déjà un foyer.");
        }

        foyer.setUniversite(universite);
        universite.setFoyer(foyer);
        return universiteRepository.save(universite);
    }
    @Override
    @Transactional
    public Universite desaffecterFoyerAUniversite(Long idUniversite) {
        Universite universite = universiteRepository.findById(idUniversite)
                .orElseThrow(() -> new EntityNotFoundException("Université introuvable : " + idUniversite));

        if (universite.getFoyer() == null) {
            throw new IllegalStateException(
                    "L'université " + idUniversite + " n'a aucun foyer affecté.");
        }

        Foyer foyer = universite.getFoyer();
        foyer.setUniversite(null);
        universite.setFoyer(null);
        foyerRepository.save(foyer);
        return universiteRepository.save(universite);
    }

}
