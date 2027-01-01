package org.example.sim.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.example.sim.models.StatutEvenement;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface StatutEvenementRepository extends JpaRepository<StatutEvenement, Integer>, JpaSpecificationExecutor<StatutEvenement> {

}
