package org.example.sim.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.example.sim.models.Evenement;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import org.example.sim.models.Visibilite;



public interface EvenementRepository extends JpaRepository<Evenement, Integer>, JpaSpecificationExecutor<Evenement> {

List<Evenement> findByIdvisibiliteVisibilites(Visibilite idvisibiliteVisibilites);



}
