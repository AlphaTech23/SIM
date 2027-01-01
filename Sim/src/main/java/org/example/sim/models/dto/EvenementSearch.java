package org.example.sim.models.dto;

import lombok.Getter;
import lombok.Setter;
import org.example.sim.models.Visibilite;

import org.example.sim.models.Membre;



@Getter @Setter
public class EvenementSearch {

	private Integer id;

	private String titreEvenement;
	private String lieuEvenement;
	private java.time.LocalDateTime dateEvenement;
	private java.time.LocalDateTime dateEvenementMin;
	private java.time.LocalDateTime dateEvenementMax;

	private java.time.LocalDateTime dateFin;
	private java.time.LocalDateTime dateFinMin;
	private java.time.LocalDateTime dateFinMax;

	private String descriptions;
	private String miniatureEvenement;
	private Visibilite idvisibiliteVisibilites;
	
	private Membre idorganisateurMembres;
	
	
}
