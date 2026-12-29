package org.example.sim.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.example.sim.models.InscriptionEvenement;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import org.example.sim.models.Evenement;



public interface InscriptionEvenementRepository extends JpaRepository<InscriptionEvenement, Integer>, JpaSpecificationExecutor<InscriptionEvenement> {

List<InscriptionEvenement> findByIdevenementEvenements(Evenement idevenementEvenements);



}
