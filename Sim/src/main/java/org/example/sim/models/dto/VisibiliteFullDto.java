package org.example.sim.models.dto;

import org.example.sim.models.Visibilite;

import org.example.sim.models.Evenement;

import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class VisibiliteFullDto {
    private Visibilite visibilite;
    
    private List<Evenement> evenements;
    
}
