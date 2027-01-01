package org.example.sim.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name="statut_evenements")
public class StatutEvenement  {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="id", unique = true, nullable = false)
	private Integer id;
	@Column(name="libelle", unique = false, nullable = false)
	@NotNull(message = "Libelle cannot be null")
	@Size(max = 100)
	private String libelle;
	

}
