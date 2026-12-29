package org.example.sim.models.dto;

import lombok.Getter;
import lombok.Setter;
import org.example.sim.models.Evenement;

import org.example.sim.models.StatutEvenement;

import org.example.sim.models.Membre;



@Getter @Setter
public class EvenementsStatutSearch {

	private Integer id;

	private Evenement idevenementEvenements;
	
	private StatutEvenement idstatutevenementStatutEvenements;
	
	private Membre idmodifieurMembres;
	
	private java.time.LocalDateTime dateModification;
	private java.time.LocalDateTime dateModificationMin;
	private java.time.LocalDateTime dateModificationMax;

	
}
