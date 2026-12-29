package org.example.sim.services.interfaces;

import org.example.sim.models.Evenement;
import org.example.sim.models.EvenementsStatut;
import org.example.sim.models.InscriptionEvenement;

import org.example.sim.models.dto.EvenementSearch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;    
import java.util.List;


public interface EvenementService {
    Page<Evenement> getAllEvenement(Pageable pageable);

    Page<Evenement> getAllEvenement(Pageable pageable, EvenementSearch object);

    Evenement getEvenementById(Integer id);

    public String exportEvenementToCSV(List<Evenement> evenement);

    

    Evenement createEvenement(Evenement evenement);

    Evenement updateEvenement(Integer id, Evenement evenement);

    void deleteEvenement(Integer id);
    

    Evenement createFullEvenement(Evenement evenement,List<EvenementsStatut> evenementsStatuts,List<InscriptionEvenement> inscriptionEvenements);
    Evenement updateFullEvenement(Integer id, Evenement evenement,List<EvenementsStatut> evenementsStatuts,List<InscriptionEvenement> inscriptionEvenements);
    void deleteFullEvenement(Integer id);
}
