package org.example.sim.services.interfaces;

import org.example.sim.models.InscriptionEvenement;
import org.example.sim.models.dto.InscriptionEvenementSearch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;    
import java.util.List;


public interface InscriptionEvenementService {
    Page<InscriptionEvenement> getAllInscriptionEvenement(Pageable pageable);

    Page<InscriptionEvenement> getAllInscriptionEvenement(Pageable pageable, InscriptionEvenementSearch object);

    InscriptionEvenement getInscriptionEvenementById(Integer id);

    public String exportInscriptionEvenementToCSV(List<InscriptionEvenement> inscriptionEvenement);

    

    InscriptionEvenement createInscriptionEvenement(InscriptionEvenement inscriptionEvenement);

    InscriptionEvenement updateInscriptionEvenement(Integer id, InscriptionEvenement inscriptionEvenement);

    void deleteInscriptionEvenement(Integer id);
    

}
