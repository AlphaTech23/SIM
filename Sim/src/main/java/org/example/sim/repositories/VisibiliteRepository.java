package org.example.sim.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.example.sim.models.Visibilite;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface VisibiliteRepository extends JpaRepository<Visibilite, Integer>, JpaSpecificationExecutor<Visibilite> {

}
