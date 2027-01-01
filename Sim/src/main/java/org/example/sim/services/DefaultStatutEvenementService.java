package org.example.sim.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;      
import org.springframework.data.jpa.domain.Specification;
import org.example.sim.models.StatutEvenement;
import org.example.sim.models.dto.StatutEvenementSearch;
import org.springframework.stereotype.Service;
import org.example.sim.repositories.StatutEvenementRepository;
import java.util.Optional;
import org.example.sim.services.interfaces.StatutEvenementService;
import org.example.sim.specification.StatutEvenementSpecification;
import org.example.sim.exception.ResourceNotFoundException;
import org.example.sim.exception.InternalServerErrorException;
import org.example.sim.utils.ExportUtils;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;


@Service
public class DefaultStatutEvenementService implements StatutEvenementService {
	private final StatutEvenementRepository statutEvenementRepository;

	public DefaultStatutEvenementService(StatutEvenementRepository statutEvenementRepository) {
	   this.statutEvenementRepository = statutEvenementRepository;
	}

	@Override
	public String exportStatutEvenementToCSV(List<StatutEvenement> statutEvenement) {
	   return ExportUtils.generateCsv(statutEvenement);
	}  

	@Override
	public Page<StatutEvenement> getAllStatutEvenement(Pageable pageable) {
	    try {
	        return statutEvenementRepository.findAll(pageable);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while retrieving statut evenement", ex);
	    }
	}

	@Override
	public Page<StatutEvenement> getAllStatutEvenement(Pageable pageable, StatutEvenementSearch object) {
	    try {
	        Specification<StatutEvenement> spec=StatutEvenementSpecification.filter(object);
	        return statutEvenementRepository.findAll(spec, pageable);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while retrieving statut evenement", ex);
	    }
	}

	@Override
	public StatutEvenement getStatutEvenementById(Integer id) {
	    Optional<StatutEvenement> statutEvenement = statutEvenementRepository.findById(id);
	    if (statutEvenement.isPresent()) {
	        return statutEvenement.get();
	    } else {
	        throw new ResourceNotFoundException("StatutEvenement not found with id : " + id);
	    }
	}

	@Override
	public StatutEvenement createStatutEvenement(StatutEvenement statutEvenement) {
	    try {
	        return statutEvenementRepository.save(statutEvenement);
	    } catch (DataIntegrityViolationException ex) {
	        throw ex;
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while creating statut evenement", ex);
	    }
	}

	@Override
	public StatutEvenement updateStatutEvenement(Integer id, StatutEvenement statutEvenement) {
	    Optional<StatutEvenement> existingStatutEvenement = statutEvenementRepository.findById(id);
	    if (existingStatutEvenement.isPresent()) {
	        statutEvenement.setId(id);
	        try {
	            return statutEvenementRepository.save(statutEvenement);
	    } catch (DataIntegrityViolationException ex) {
	            throw ex;    
	    } catch (Exception ex) {
	            throw new InternalServerErrorException("Error while updating statut evenement", ex);
	        }
	    } else {
	        throw new ResourceNotFoundException("StatutEvenement not found with id : " + id);
	    }
	}

	@Override
	public void deleteStatutEvenement(Integer id) {
	    try {
	        statutEvenementRepository.deleteById(id);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while deleting statut evenement", ex);
	    }
	}



}
