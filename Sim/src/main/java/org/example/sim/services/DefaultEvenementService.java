package org.example.sim.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;      
import org.springframework.data.jpa.domain.Specification;
import org.example.sim.models.Evenement;
import org.example.sim.models.dto.EvenementSearch;
import org.springframework.stereotype.Service;
import org.example.sim.repositories.EvenementRepository;
import java.util.Optional;
import org.example.sim.services.interfaces.EvenementService;
import org.example.sim.specification.EvenementSpecification;
import org.example.sim.exception.ResourceNotFoundException;
import org.example.sim.exception.InternalServerErrorException;
import org.example.sim.utils.ExportUtils;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;

import jakarta.transaction.Transactional;
import java.util.stream.Collectors;
import org.example.sim.repositories.EvenementsStatutRepository;
import org.example.sim.models.EvenementsStatut;
import org.example.sim.repositories.InscriptionEvenementRepository;
import org.example.sim.models.InscriptionEvenement;


@Service
public class DefaultEvenementService implements EvenementService {
	private final EvenementRepository evenementRepository;
private final EvenementsStatutRepository evenementsStatutRepository;
private final InscriptionEvenementRepository inscriptionEvenementRepository;


	public DefaultEvenementService(EvenementRepository evenementRepository, EvenementsStatutRepository evenementsStatutRepository, InscriptionEvenementRepository inscriptionEvenementRepository) {
	   this.evenementRepository = evenementRepository;
this.evenementsStatutRepository = evenementsStatutRepository;
this.inscriptionEvenementRepository = inscriptionEvenementRepository;

	}

	@Override
	public String exportEvenementToCSV(List<Evenement> evenement) {
	   return ExportUtils.generateCsv(evenement);
	}  

	@Override
	public Page<Evenement> getAllEvenement(Pageable pageable) {
	    try {
	        return evenementRepository.findAll(pageable);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while retrieving evenement", ex);
	    }
	}

	@Override
	public Page<Evenement> getAllEvenement(Pageable pageable, EvenementSearch object) {
	    try {
	        Specification<Evenement> spec=EvenementSpecification.filter(object);
	        return evenementRepository.findAll(spec, pageable);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while retrieving evenement", ex);
	    }
	}

	@Override
	public Evenement getEvenementById(Integer id) {
	    Optional<Evenement> evenement = evenementRepository.findById(id);
	    if (evenement.isPresent()) {
	        return evenement.get();
	    } else {
	        throw new ResourceNotFoundException("Evenement not found with id : " + id);
	    }
	}

	@Override
	public Evenement createEvenement(Evenement evenement) {
	    try {
	        return evenementRepository.save(evenement);
	    } catch (DataIntegrityViolationException ex) {
	        throw ex;
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while creating evenement", ex);
	    }
	}

	@Override
	public Evenement updateEvenement(Integer id, Evenement evenement) {
	    Optional<Evenement> existingEvenement = evenementRepository.findById(id);
	    if (existingEvenement.isPresent()) {
	        evenement.setId(id);
	        try {
	            return evenementRepository.save(evenement);
	    } catch (DataIntegrityViolationException ex) {
	            throw ex;    
	    } catch (Exception ex) {
	            throw new InternalServerErrorException("Error while updating evenement", ex);
	        }
	    } else {
	        throw new ResourceNotFoundException("Evenement not found with id : " + id);
	    }
	}

	@Override
	public void deleteEvenement(Integer id) {
	    try {
	        evenementRepository.deleteById(id);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while deleting evenement", ex);
	    }
	}


@Override
@Transactional
public Evenement createFullEvenement(Evenement evenement, List<EvenementsStatut> evenementsStatuts, List<InscriptionEvenement> inscriptionEvenements) {
  try {
    evenement = evenementRepository.save(evenement);
    
    for (EvenementsStatut evenementsStatut : evenementsStatuts) {
      evenementsStatut.setIdevenementEvenements(evenement);
      evenementsStatut.setId(null);
    }
    
    evenementsStatutRepository.saveAll(evenementsStatuts);
    for (InscriptionEvenement inscriptionEvenement : inscriptionEvenements) {
      inscriptionEvenement.setIdevenementEvenements(evenement);
      inscriptionEvenement.setId(null);
    }
    
    inscriptionEvenementRepository.saveAll(inscriptionEvenements);
    
    
    return evenement;
  } catch (Exception ex) {
    throw new InternalServerErrorException(
    "Error during atomic creation of Evenement and its details.", ex);
  }
}
  
@Override
@Transactional
public Evenement updateFullEvenement(Integer id, Evenement evenement, List<EvenementsStatut> evenementsStatuts, List<InscriptionEvenement> inscriptionEvenements) {
  try {
    if (!evenementRepository.existsById(id)) {
      throw new ResourceNotFoundException("Evenement not found with id: " + id);
    }

    evenement.setId(id);
    evenement = evenementRepository.save(evenement);

    List<EvenementsStatut> existingEvenementsStatuts = evenementsStatutRepository.findByIdevenementEvenements(evenement);

    List<EvenementsStatut> evenementsStatutsToDelete = existingEvenementsStatuts.stream()
      .filter(existing -> evenementsStatuts.stream()
      .noneMatch(current -> current.getId() != null && current.getId().equals(existing.getId())))
      .collect(Collectors.toList());
    if (!evenementsStatutsToDelete.isEmpty()) {
      evenementsStatutRepository.deleteAll(evenementsStatutsToDelete);
    }

    for (EvenementsStatut evenementsStatut : evenementsStatuts) {
      evenementsStatut.setIdevenementEvenements(evenement);
      
      if (evenementsStatut.getId() != null && 
          existingEvenementsStatuts.stream()
            .anyMatch(e -> e.getId().equals(evenementsStatut.getId()))) {
          evenementsStatutRepository.save(evenementsStatut);
      } else {
          evenementsStatut.setId(null);
          evenementsStatutRepository.save(evenementsStatut);
      }
    }
    List<InscriptionEvenement> existingInscriptionEvenements = inscriptionEvenementRepository.findByIdevenementEvenements(evenement);

    List<InscriptionEvenement> inscriptionEvenementsToDelete = existingInscriptionEvenements.stream()
      .filter(existing -> inscriptionEvenements.stream()
      .noneMatch(current -> current.getId() != null && current.getId().equals(existing.getId())))
      .collect(Collectors.toList());
    if (!inscriptionEvenementsToDelete.isEmpty()) {
      inscriptionEvenementRepository.deleteAll(inscriptionEvenementsToDelete);
    }

    for (InscriptionEvenement inscriptionEvenement : inscriptionEvenements) {
      inscriptionEvenement.setIdevenementEvenements(evenement);
      
      if (inscriptionEvenement.getId() != null && 
          existingInscriptionEvenements.stream()
            .anyMatch(e -> e.getId().equals(inscriptionEvenement.getId()))) {
          inscriptionEvenementRepository.save(inscriptionEvenement);
      } else {
          inscriptionEvenement.setId(null);
          inscriptionEvenementRepository.save(inscriptionEvenement);
      }
    }
    
    
    return evenement;
  } catch (ResourceNotFoundException ex) {
    throw ex;
  } catch (Exception ex) {
    throw new InternalServerErrorException("Error during atomic update of Evenement and its details.", ex);
  }
}
  
  @Override
  @Transactional
  public void deleteFullEvenement(Integer id) {
  try {
  Evenement evenement = evenementRepository.findById(id)
  .orElseThrow(() -> new ResourceNotFoundException(
  "Evenement not found with id: " + id));
        
        List<EvenementsStatut> evenementsStatutsToDelete = evenementsStatutRepository.findByIdevenementEvenements(evenement);
        
        if (!evenementsStatutsToDelete.isEmpty()) {
            evenementsStatutRepository.deleteAll(evenementsStatutsToDelete);
        }
        List<InscriptionEvenement> inscriptionEvenementsToDelete = inscriptionEvenementRepository.findByIdevenementEvenements(evenement);
        
        if (!inscriptionEvenementsToDelete.isEmpty()) {
            inscriptionEvenementRepository.deleteAll(inscriptionEvenementsToDelete);
        }
        
        
        evenementRepository.delete(evenement);
        
    } catch (ResourceNotFoundException ex) {
        throw ex;
    } catch (Exception ex) {
        throw new InternalServerErrorException(
            "Error during atomic deletion of Evenement and its details.", ex);
}
}
  

}
