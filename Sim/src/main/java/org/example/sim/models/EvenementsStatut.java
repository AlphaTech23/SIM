package org.example.sim.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name="evenements_statut")
public class EvenementsStatut  {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="id", unique = true, nullable = false)
	private Integer id;
	@ManyToOne
	@JoinColumn(name="id_evenement")
	@NotNull(message = "IdEvenement cannot be null")
	private Evenement idevenementEvenements;
	@ManyToOne
	@JoinColumn(name="id_statut_evenement")
	@NotNull(message = "IdStatutEvenement cannot be null")
	private StatutEvenement idstatutevenementStatutEvenements;
	@ManyToOne
	@JoinColumn(name="id_modifieur")
	@NotNull(message = "IdModifieur cannot be null")
	private Membre idmodifieurMembres;
	@Column(name="date_modification", unique = false, nullable = false)
	@NotNull(message = "DateModification cannot be null")
	private java.time.LocalDateTime dateModification;
	

}
