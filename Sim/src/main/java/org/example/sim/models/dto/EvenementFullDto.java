package org.example.sim.models.dto;

import org.example.sim.models.Evenement;

import org.example.sim.models.EvenementsStatut;
import org.example.sim.models.InscriptionEvenement;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class EvenementFullDto {
    private Evenement evenement;
    
    private List<EvenementsStatut> evenementsStatuts;
    private List<InscriptionEvenement> inscriptionEvenements;
    
}
