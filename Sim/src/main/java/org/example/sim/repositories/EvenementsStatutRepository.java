package org.example.sim.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.example.sim.models.EvenementsStatut;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import org.example.sim.models.Evenement;



public interface EvenementsStatutRepository extends JpaRepository<EvenementsStatut, Integer>, JpaSpecificationExecutor<EvenementsStatut> {

List<EvenementsStatut> findByIdevenementEvenements(Evenement idevenementEvenements);



}
