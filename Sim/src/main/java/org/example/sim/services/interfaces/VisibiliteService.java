package org.example.sim.services.interfaces;

import org.example.sim.models.Visibilite;
import org.example.sim.models.Evenement;

import org.example.sim.models.dto.VisibiliteSearch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;    
import java.util.List;


public interface VisibiliteService {
    Page<Visibilite> getAllVisibilite(Pageable pageable);

    Page<Visibilite> getAllVisibilite(Pageable pageable, VisibiliteSearch object);

    Visibilite getVisibiliteById(Integer id);

    public String exportVisibiliteToCSV(List<Visibilite> visibilite);

    

    Visibilite createVisibilite(Visibilite visibilite);

    Visibilite updateVisibilite(Integer id, Visibilite visibilite);

    void deleteVisibilite(Integer id);
    

    Visibilite createFullVisibilite(Visibilite visibilite,List<Evenement> evenements);
    Visibilite updateFullVisibilite(Integer id, Visibilite visibilite,List<Evenement> evenements);
    void deleteFullVisibilite(Integer id);
}
