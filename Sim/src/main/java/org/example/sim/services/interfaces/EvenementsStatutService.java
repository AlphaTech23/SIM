package org.example.sim.services.interfaces;

import org.example.sim.models.EvenementsStatut;
import org.example.sim.models.dto.EvenementsStatutSearch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;    
import java.util.List;


public interface EvenementsStatutService {
    Page<EvenementsStatut> getAllEvenementsStatut(Pageable pageable);

    Page<EvenementsStatut> getAllEvenementsStatut(Pageable pageable, EvenementsStatutSearch object);

    EvenementsStatut getEvenementsStatutById(Integer id);

    public String exportEvenementsStatutToCSV(List<EvenementsStatut> evenementsStatut);

    

    EvenementsStatut createEvenementsStatut(EvenementsStatut evenementsStatut);

    EvenementsStatut updateEvenementsStatut(Integer id, EvenementsStatut evenementsStatut);

    void deleteEvenementsStatut(Integer id);
    

}
