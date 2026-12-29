package org.example.sim.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;      
import org.springframework.data.jpa.domain.Specification;
import org.example.sim.models.EvenementsStatut;
import org.example.sim.models.dto.EvenementsStatutSearch;
import org.springframework.stereotype.Service;
import org.example.sim.repositories.EvenementsStatutRepository;
import java.util.Optional;
import org.example.sim.services.interfaces.EvenementsStatutService;
import org.example.sim.specification.EvenementsStatutSpecification;
import org.example.sim.exception.ResourceNotFoundException;
import org.example.sim.exception.InternalServerErrorException;
import org.example.sim.utils.ExportUtils;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;


@Service
public class DefaultEvenementsStatutService implements EvenementsStatutService {
	private final EvenementsStatutRepository evenementsStatutRepository;

	public DefaultEvenementsStatutService(EvenementsStatutRepository evenementsStatutRepository) {
	   this.evenementsStatutRepository = evenementsStatutRepository;
	}

	@Override
	public String exportEvenementsStatutToCSV(List<EvenementsStatut> evenementsStatut) {
	   return ExportUtils.generateCsv(evenementsStatut);
	}  

	@Override
	public Page<EvenementsStatut> getAllEvenementsStatut(Pageable pageable) {
	    try {
	        return evenementsStatutRepository.findAll(pageable);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while retrieving evenements statut", ex);
	    }
	}

	@Override
	public Page<EvenementsStatut> getAllEvenementsStatut(Pageable pageable, EvenementsStatutSearch object) {
	    try {
	        Specification<EvenementsStatut> spec=EvenementsStatutSpecification.filter(object);
	        return evenementsStatutRepository.findAll(spec, pageable);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while retrieving evenements statut", ex);
	    }
	}

	@Override
	public EvenementsStatut getEvenementsStatutById(Integer id) {
	    Optional<EvenementsStatut> evenementsStatut = evenementsStatutRepository.findById(id);
	    if (evenementsStatut.isPresent()) {
	        return evenementsStatut.get();
	    } else {
	        throw new ResourceNotFoundException("EvenementsStatut not found with id : " + id);
	    }
	}

	@Override
	public EvenementsStatut createEvenementsStatut(EvenementsStatut evenementsStatut) {
	    try {
	        return evenementsStatutRepository.save(evenementsStatut);
	    } catch (DataIntegrityViolationException ex) {
	        throw ex;
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while creating evenements statut", ex);
	    }
	}

	@Override
	public EvenementsStatut updateEvenementsStatut(Integer id, EvenementsStatut evenementsStatut) {
	    Optional<EvenementsStatut> existingEvenementsStatut = evenementsStatutRepository.findById(id);
	    if (existingEvenementsStatut.isPresent()) {
	        evenementsStatut.setId(id);
	        try {
	            return evenementsStatutRepository.save(evenementsStatut);
	    } catch (DataIntegrityViolationException ex) {
	            throw ex;    
	    } catch (Exception ex) {
	            throw new InternalServerErrorException("Error while updating evenements statut", ex);
	        }
	    } else {
	        throw new ResourceNotFoundException("EvenementsStatut not found with id : " + id);
	    }
	}

	@Override
	public void deleteEvenementsStatut(Integer id) {
	    try {
	        evenementsStatutRepository.deleteById(id);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while deleting evenements statut", ex);
	    }
	}



}
