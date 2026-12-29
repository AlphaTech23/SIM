package org.example.sim.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;      
import org.springframework.data.jpa.domain.Specification;
import org.example.sim.models.InscriptionEvenement;
import org.example.sim.models.dto.InscriptionEvenementSearch;
import org.springframework.stereotype.Service;
import org.example.sim.repositories.InscriptionEvenementRepository;
import java.util.Optional;
import org.example.sim.services.interfaces.InscriptionEvenementService;
import org.example.sim.specification.InscriptionEvenementSpecification;
import org.example.sim.exception.ResourceNotFoundException;
import org.example.sim.exception.InternalServerErrorException;
import org.example.sim.utils.ExportUtils;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;


@Service
public class DefaultInscriptionEvenementService implements InscriptionEvenementService {
	private final InscriptionEvenementRepository inscriptionEvenementRepository;

	public DefaultInscriptionEvenementService(InscriptionEvenementRepository inscriptionEvenementRepository) {
	   this.inscriptionEvenementRepository = inscriptionEvenementRepository;
	}

	@Override
	public String exportInscriptionEvenementToCSV(List<InscriptionEvenement> inscriptionEvenement) {
	   return ExportUtils.generateCsv(inscriptionEvenement);
	}  

	@Override
	public Page<InscriptionEvenement> getAllInscriptionEvenement(Pageable pageable) {
	    try {
	        return inscriptionEvenementRepository.findAll(pageable);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while retrieving inscription evenement", ex);
	    }
	}

	@Override
	public Page<InscriptionEvenement> getAllInscriptionEvenement(Pageable pageable, InscriptionEvenementSearch object) {
	    try {
	        Specification<InscriptionEvenement> spec=InscriptionEvenementSpecification.filter(object);
	        return inscriptionEvenementRepository.findAll(spec, pageable);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while retrieving inscription evenement", ex);
	    }
	}

	@Override
	public InscriptionEvenement getInscriptionEvenementById(Integer id) {
	    Optional<InscriptionEvenement> inscriptionEvenement = inscriptionEvenementRepository.findById(id);
	    if (inscriptionEvenement.isPresent()) {
	        return inscriptionEvenement.get();
	    } else {
	        throw new ResourceNotFoundException("InscriptionEvenement not found with id : " + id);
	    }
	}

	@Override
	public InscriptionEvenement createInscriptionEvenement(InscriptionEvenement inscriptionEvenement) {
	    try {
	        return inscriptionEvenementRepository.save(inscriptionEvenement);
	    } catch (DataIntegrityViolationException ex) {
	        throw ex;
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while creating inscription evenement", ex);
	    }
	}

	@Override
	public InscriptionEvenement updateInscriptionEvenement(Integer id, InscriptionEvenement inscriptionEvenement) {
	    Optional<InscriptionEvenement> existingInscriptionEvenement = inscriptionEvenementRepository.findById(id);
	    if (existingInscriptionEvenement.isPresent()) {
	        inscriptionEvenement.setId(id);
	        try {
	            return inscriptionEvenementRepository.save(inscriptionEvenement);
	    } catch (DataIntegrityViolationException ex) {
	            throw ex;    
	    } catch (Exception ex) {
	            throw new InternalServerErrorException("Error while updating inscription evenement", ex);
	        }
	    } else {
	        throw new ResourceNotFoundException("InscriptionEvenement not found with id : " + id);
	    }
	}

	@Override
	public void deleteInscriptionEvenement(Integer id) {
	    try {
	        inscriptionEvenementRepository.deleteById(id);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while deleting inscription evenement", ex);
	    }
	}



}
