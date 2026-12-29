package org.example.sim.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name="evenements")
public class Evenement  {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="id", unique = true, nullable = false)
	private Integer id;
	@Column(name="titre_evenement", unique = false, nullable = false)
	@NotNull(message = "TitreEvenement cannot be null")
	@Size(max = 200)
	private String titreEvenement;
	@Column(name="lieu_evenement", unique = false, nullable = false)
	@NotNull(message = "LieuEvenement cannot be null")
	@Size(max = 200)
	private String lieuEvenement;
	@Column(name="date_evenement", unique = false, nullable = false)
	@NotNull(message = "DateEvenement cannot be null")
	private java.time.LocalDateTime dateEvenement;
	@Column(name="date_fin", unique = false, nullable = false)
	@NotNull(message = "DateFin cannot be null")
	private java.time.LocalDateTime dateFin;
	@Column(name="descriptions", unique = false, nullable = true)
	@Size(max = 2147483647)
	private String descriptions;
	@Column(name="miniature_evenement", unique = false, nullable = true)
	@Size(max = 200)
	private String miniatureEvenement;
	@ManyToOne
	@JoinColumn(name="id_visibilite")
	@NotNull(message = "IdVisibilite cannot be null")
	private Visibilite idvisibiliteVisibilites;
	@ManyToOne
	@JoinColumn(name="id_organisateur")
	@NotNull(message = "IdOrganisateur cannot be null")
	private Membre idorganisateurMembres;
	

}
