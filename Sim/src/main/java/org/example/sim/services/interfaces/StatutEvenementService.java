package org.example.sim.services.interfaces;

import org.example.sim.models.StatutEvenement;
import org.example.sim.models.dto.StatutEvenementSearch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;    
import java.util.List;


public interface StatutEvenementService {
    Page<StatutEvenement> getAllStatutEvenement(Pageable pageable);

    Page<StatutEvenement> getAllStatutEvenement(Pageable pageable, StatutEvenementSearch object);

    StatutEvenement getStatutEvenementById(Integer id);

    public String exportStatutEvenementToCSV(List<StatutEvenement> statutEvenement);

    

    StatutEvenement createStatutEvenement(StatutEvenement statutEvenement);

    StatutEvenement updateStatutEvenement(Integer id, StatutEvenement statutEvenement);

    void deleteStatutEvenement(Integer id);
    

}
