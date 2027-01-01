package org.example.sim.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name="inscription_evenements")
public class InscriptionEvenement  {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="id", unique = true, nullable = false)
	private Integer id;
	@ManyToOne
	@JoinColumn(name="id_evenement")
	@NotNull(message = "IdEvenement cannot be null")
	private Evenement idevenementEvenements;
	@ManyToOne
	@JoinColumn(name="id_utilisateur")
	@NotNull(message = "IdUtilisateur cannot be null")
	private Membre idutilisateurMembres;
	@Column(name="date_inscription", unique = false, nullable = true)
	private java.time.LocalDateTime dateInscription;
	

}
