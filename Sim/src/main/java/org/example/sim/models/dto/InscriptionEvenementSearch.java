package org.example.sim.models.dto;

import lombok.Getter;
import lombok.Setter;
import org.example.sim.models.Evenement;

import org.example.sim.models.Membre;



@Getter @Setter
public class InscriptionEvenementSearch {

	private Integer id;

	private Evenement idevenementEvenements;
	
	private Membre idutilisateurMembres;
	
	private java.time.LocalDateTime dateInscription;
	private java.time.LocalDateTime dateInscriptionMin;
	private java.time.LocalDateTime dateInscriptionMax;

	
}
