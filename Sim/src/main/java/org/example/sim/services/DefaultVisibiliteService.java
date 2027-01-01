package org.example.sim.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;      
import org.springframework.data.jpa.domain.Specification;
import org.example.sim.models.Visibilite;
import org.example.sim.models.dto.VisibiliteSearch;
import org.springframework.stereotype.Service;
import org.example.sim.repositories.VisibiliteRepository;
import java.util.Optional;
import org.example.sim.services.interfaces.VisibiliteService;
import org.example.sim.specification.VisibiliteSpecification;
import org.example.sim.exception.ResourceNotFoundException;
import org.example.sim.exception.InternalServerErrorException;
import org.example.sim.utils.ExportUtils;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.List;

import jakarta.transaction.Transactional;
import java.util.stream.Collectors;
import org.example.sim.repositories.EvenementRepository;
import org.example.sim.models.Evenement;


@Service
public class DefaultVisibiliteService implements VisibiliteService {
	private final VisibiliteRepository visibiliteRepository;
private final EvenementRepository evenementRepository;


	public DefaultVisibiliteService(VisibiliteRepository visibiliteRepository, EvenementRepository evenementRepository) {
	   this.visibiliteRepository = visibiliteRepository;
this.evenementRepository = evenementRepository;

	}

	@Override
	public String exportVisibiliteToCSV(List<Visibilite> visibilite) {
	   return ExportUtils.generateCsv(visibilite);
	}  

	@Override
	public Page<Visibilite> getAllVisibilite(Pageable pageable) {
	    try {
	        return visibiliteRepository.findAll(pageable);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while retrieving visibilite", ex);
	    }
	}

	@Override
	public Page<Visibilite> getAllVisibilite(Pageable pageable, VisibiliteSearch object) {
	    try {
	        Specification<Visibilite> spec=VisibiliteSpecification.filter(object);
	        return visibiliteRepository.findAll(spec, pageable);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while retrieving visibilite", ex);
	    }
	}

	@Override
	public Visibilite getVisibiliteById(Integer id) {
	    Optional<Visibilite> visibilite = visibiliteRepository.findById(id);
	    if (visibilite.isPresent()) {
	        return visibilite.get();
	    } else {
	        throw new ResourceNotFoundException("Visibilite not found with id : " + id);
	    }
	}

	@Override
	public Visibilite createVisibilite(Visibilite visibilite) {
	    try {
	        return visibiliteRepository.save(visibilite);
	    } catch (DataIntegrityViolationException ex) {
	        throw ex;
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while creating visibilite", ex);
	    }
	}

	@Override
	public Visibilite updateVisibilite(Integer id, Visibilite visibilite) {
	    Optional<Visibilite> existingVisibilite = visibiliteRepository.findById(id);
	    if (existingVisibilite.isPresent()) {
	        visibilite.setId(id);
	        try {
	            return visibiliteRepository.save(visibilite);
	    } catch (DataIntegrityViolationException ex) {
	            throw ex;    
	    } catch (Exception ex) {
	            throw new InternalServerErrorException("Error while updating visibilite", ex);
	        }
	    } else {
	        throw new ResourceNotFoundException("Visibilite not found with id : " + id);
	    }
	}

	@Override
	public void deleteVisibilite(Integer id) {
	    try {
	        visibiliteRepository.deleteById(id);
	    } catch (Exception ex) {
	        throw new InternalServerErrorException("Error while deleting visibilite", ex);
	    }
	}


@Override
@Transactional
public Visibilite createFullVisibilite(Visibilite visibilite, List<Evenement> evenements) {
  try {
    visibilite = visibiliteRepository.save(visibilite);
    
    for (Evenement evenement : evenements) {
      evenement.setIdvisibiliteVisibilites(visibilite);
      evenement.setId(null);
    }
    
    evenementRepository.saveAll(evenements);
    
    
    return visibilite;
  } catch (Exception ex) {
    throw new InternalServerErrorException(
    "Error during atomic creation of Visibilite and its details.", ex);
  }
}
  
@Override
@Transactional
public Visibilite updateFullVisibilite(Integer id, Visibilite visibilite, List<Evenement> evenements) {
  try {
    if (!visibiliteRepository.existsById(id)) {
      throw new ResourceNotFoundException("Visibilite not found with id: " + id);
    }

    visibilite.setId(id);
    visibilite = visibiliteRepository.save(visibilite);

    List<Evenement> existingEvenements = evenementRepository.findByIdvisibiliteVisibilites(visibilite);

    List<Evenement> evenementsToDelete = existingEvenements.stream()
      .filter(existing -> evenements.stream()
      .noneMatch(current -> current.getId() != null && current.getId().equals(existing.getId())))
      .collect(Collectors.toList());
    if (!evenementsToDelete.isEmpty()) {
      evenementRepository.deleteAll(evenementsToDelete);
    }

    for (Evenement evenement : evenements) {
      evenement.setIdvisibiliteVisibilites(visibilite);
      
      if (evenement.getId() != null && 
          existingEvenements.stream()
            .anyMatch(e -> e.getId().equals(evenement.getId()))) {
          evenementRepository.save(evenement);
      } else {
          evenement.setId(null);
          evenementRepository.save(evenement);
      }
    }
    
    
    return visibilite;
  } catch (ResourceNotFoundException ex) {
    throw ex;
  } catch (Exception ex) {
    throw new InternalServerErrorException("Error during atomic update of Visibilite and its details.", ex);
  }
}
  
  @Override
  @Transactional
  public void deleteFullVisibilite(Integer id) {
  try {
  Visibilite visibilite = visibiliteRepository.findById(id)
  .orElseThrow(() -> new ResourceNotFoundException(
  "Visibilite not found with id: " + id));
        
        List<Evenement> evenementsToDelete = evenementRepository.findByIdvisibiliteVisibilites(visibilite);
        
        if (!evenementsToDelete.isEmpty()) {
            evenementRepository.deleteAll(evenementsToDelete);
        }
        
        
        visibiliteRepository.delete(visibilite);
        
    } catch (ResourceNotFoundException ex) {
        throw ex;
    } catch (Exception ex) {
        throw new InternalServerErrorException(
            "Error during atomic deletion of Visibilite and its details.", ex);
}
}
  

}
