package org.example.sim.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.example.sim.models.Evenement;
import org.example.sim.models.dto.EvenementSearch;
import org.springframework.web.bind.annotation.*;
import org.example.sim.services.interfaces.EvenementService;
import org.example.sim.services.interfaces.EvenementsStatutService;
import org.example.sim.models.dto.EvenementsStatutSearch;
import org.example.sim.models.EvenementsStatut;
import org.example.sim.services.interfaces.InscriptionEvenementService;
import org.example.sim.models.dto.InscriptionEvenementSearch;
import org.example.sim.models.InscriptionEvenement;


import org.example.sim.models.dto.EvenementFullDto;

import org.example.sim.utils.WebUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.validation.BindingResult;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.HashMap;

import org.example.sim.dto.RestResponse;
import org.example.sim.exception.ResourceNotFoundException;
import java.util.List;

@RestController
@RequestMapping("/evenements")
@Tag(name = "Evenement", description = "Evenement Management APIs")
public class EvenementController  {
	private final EvenementService evenementService;
private final EvenementsStatutService evenementsstatutService;
private final InscriptionEvenementService inscriptionevenementService;


	public EvenementController(EvenementService evenementService, EvenementsStatutService evenementsstatutService, InscriptionEvenementService inscriptionevenementService) {
	   this.evenementService = evenementService;
	this.evenementsstatutService = evenementsstatutService;
	this.inscriptionevenementService = inscriptionevenementService;
	
	}

	@Operation(
	    summary = "Retrieve all evenement",
	    description = "Get a paginated and sorted list of evenement items. Returns an empty list if no data is found."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the paginated list of evenement",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "204",
	        description = "No evenement found"
	    )
	})
	@GetMapping
	public ResponseEntity<RestResponse<Page<Evenement>>> getAllEvenements(
	    @Parameter(description = "Page number (0-indexed)", example = "0")
	    @RequestParam(defaultValue = "0") int page,
	
	    @Parameter(description = "Size of the page", example = "10")
	    @RequestParam(defaultValue = "10") int size,
	
	    @Parameter(
	        description = "Sorting criteria in the format: property,(asc|desc). "
	                + "Multiple sort criteria can be passed using semicolon separator. "
	                + "Example: id,asc;name,desc",
	        example = "id,asc"
	    )
	    @RequestParam(defaultValue = "id,asc") String sortParam) {
	
	    Sort sortObj = WebUtils.createSortObject(sortParam);
	    Pageable pageable = PageRequest.of(page, size, sortObj);
	    Page<Evenement> evenements = evenementService.getAllEvenement(pageable);
	
	    String message = "evenement retrieved successfully";
	
	    if(!evenements.hasContent()) {
	            message = "No evenement found";
	            throw new ResourceNotFoundException(message);
	    }
	
	    RestResponse<Page<Evenement>> response = RestResponse.buildSuccessResponse(
	            HttpStatus.OK,
	            message,
	            evenements
	    );
	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	@Operation(
	    summary = "Retrieve all evenement",
	    description = "Get a paginated and sorted list of evenement items. Returns an empty list if no data is found."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the paginated list of evenement",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "204",
	        description = "No evenement found"
	    )
	})
	@PostMapping("/search")
	public ResponseEntity<RestResponse<Page<Evenement>>> getAllEvenements(
	    @Parameter(description = "Page number (0-indexed)", example = "0")
	    @RequestParam(defaultValue = "0") int page,
	
	    @Parameter(description = "Size of the page", example = "10")
	    @RequestParam(defaultValue = "10") int size,
	
	    @Parameter(
	        description = "Sorting criteria in the format: property,(asc|desc). "
	                + "Multiple sort criteria can be passed using semicolon separator. "
	                + "Example: id,asc;name,desc",
	        example = "id,asc"
	    )
	    @RequestParam(defaultValue = "id,asc") String sortParam,
	    @RequestBody EvenementSearch object) {
	
	    Sort sortObj = WebUtils.createSortObject(sortParam);
	    Pageable pageable = PageRequest.of(page, size, sortObj);
	    Page<Evenement> evenements = evenementService.getAllEvenement(pageable, object);
	
	    String message = "evenement retrieved successfully";
	
	    if(!evenements.hasContent()) {
	            message = "No evenement found";
	            throw new ResourceNotFoundException(message);
	    }
	
	    RestResponse<Page<Evenement>> response = RestResponse.buildSuccessResponse(
	            HttpStatus.OK,
	            message,
	            evenements
	    );
	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	@Operation(
	    summary = "Get evenement by ID",
	    description = "Retrieve a specific evenement item by its ID"
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the evenement",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "404",
	        description = "Evenement not found with the provided ID"
	    )
	})
	@GetMapping("/{id}")
	public ResponseEntity<RestResponse<Evenement>> getEvenementById(
	    @Parameter(description = "ID of the evenement to retrieve", required = true)
	    @PathVariable Integer id
	) {
	    Evenement evenement = evenementService.getEvenementById(id);
	    RestResponse<Evenement> response = RestResponse.buildSuccessResponse(HttpStatus.OK,
	            "evenement retrieved successfully", evenement);
	    return ResponseEntity.ok(response);
	}
	@Operation(
	     summary = "Export Evenement to CSV",
	     description = "Generate a CSV file from a provided list of Evenement objects."
	)
	@ApiResponses({
	   @ApiResponse(
	   responseCode = "200",
	   description = "CSV file successfully generated",
	   content = @Content(mediaType = "text/csv")
	   ),
	   @ApiResponse(
	   responseCode = "400",
	   description = "Invalid or empty list provided"
	   )
	})
	@PostMapping(value = "/export/csv", consumes = "application/json", produces = "text/csv")
	public ResponseEntity<byte[]> exportEvenementToCsv(@RequestBody List<Evenement> evenement) {
	  
	  String csvContent = evenementService.exportEvenementToCSV(evenement);
	  
	  return ResponseEntity.ok()
	   .header("Content-Disposition", "attachment; filename=data.csv")
	   .contentType(org.springframework.http.MediaType.TEXT_PLAIN)
	   .body(csvContent.getBytes(java.nio.charset.StandardCharsets.UTF_8));
	}
 

	@Operation(
	    summary = "Create new evenement",

	    description = "Create a new evenement and its details. The operation is atomic: all or nothing."
	)
	@ApiResponses({
	   @ApiResponse(
	     responseCode = "201",
	     description = "Evenement created successfully",
	     content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))
	   ),
	   @ApiResponse(
	     responseCode = "400",
	     description = "Validation failed for one or more entities"
	   ),
	   @ApiResponse(
	     responseCode = "500",
	     description = "Internal server error"
	   )
	})
	@PostMapping
	public ResponseEntity<?> createFullEvenement(
	    @Parameter(description = "Evenement object to be created with evenementsStatuts{{#unless @last}}, {{/unless}}inscriptionEvenements{{#unless @last}}, {{/unless}}", required = true)
	    @RequestBody @Valid EvenementFullDto dto,
	    BindingResult bindingResult
	) {
	  if (bindingResult.hasErrors()) {
	    HashMap<String, String> errors = new HashMap<>();
	    bindingResult.getFieldErrors().forEach(error -> {
	      	errors.put(error.getField(), error.getDefaultMessage());
	    });
	    RestResponse<HashMap<String, String>> errorResponse =
	    RestResponse.buildErrorResponse(HttpStatus.BAD_REQUEST,
	    "Validation failed", errors);
	    return ResponseEntity.badRequest().body(errorResponse);
	 }
	  
	  try {
	    Evenement evenement = dto.getEvenement();
	    List<EvenementsStatut> evenementsStatuts = dto.getEvenementsStatuts();
	    List<InscriptionEvenement> inscriptionEvenements = dto.getInscriptionEvenements();
	    
	    Evenement createdEvenement = evenementService.createFullEvenement(evenement, evenementsStatuts, inscriptionEvenements);
	    RestResponse<Evenement> response = RestResponse.buildSuccessResponse(
	      HttpStatus.CREATED,
	      "Evenement and its details created successfully (Atomic operation)",
	      createdEvenement
	    );
	    return ResponseEntity.status(HttpStatus.CREATED).body(response);
	  } catch (DataIntegrityViolationException ex) {
	    String message = String.format("A database error occurred during the transaction (e.g., constraint violation): %s",
	      	ex.getRootCause() != null ? ex.getRootCause().getMessage() : ex.getMessage());
	    RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
	      HttpStatus.BAD_REQUEST,
	      message,
	      null
	    );
	    return ResponseEntity.badRequest().body(errorResponse);
	  } catch (Exception ex) {
	    RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
	      HttpStatus.INTERNAL_SERVER_ERROR,
	      String.format("An unexpected error occurred while creating the evenement: %s", ex.getMessage()),
	      null
	    );
	    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
	  }
	}

 
	@Operation(
	    summary = "Update existing evenement",

          description = "Update an existing evenement and its details. The operation is atomic: all or nothing."
      )
      @ApiResponses({
      @ApiResponse(
      responseCode = "200",
      description = "Evenement updated successfully",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))
      ),
      @ApiResponse(
      responseCode = "404",
      description = "Evenement not found with the provided ID"
      ),
      @ApiResponse(
      responseCode = "400",
      description = "Validation failed or database constraint violation"
      ),
      @ApiResponse(
      responseCode = "500",
      description = "Internal server error"
      )
    })
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFullEvenement(
      @Parameter(description = "ID of the evenement to update", required = true)
      @PathVariable Integer id,
      @Parameter(description = "Updated evenement object with evenementsStatuts{{#unless @last}}, {{/unless}}inscriptionEvenements{{#unless @last}}, {{/unless}}", required = true)
      @RequestBody @Valid EvenementFullDto dto,
      BindingResult bindingResult
    ) {
      if (bindingResult.hasErrors()) {
        HashMap<String, String> errors = new HashMap<>();
        bindingResult.getFieldErrors().forEach(error -> {
        errors.put(error.getField(), error.getDefaultMessage());
        });
        RestResponse<HashMap<String, String>> errorResponse =
        RestResponse.buildErrorResponse(HttpStatus.BAD_REQUEST,
        "Validation failed", errors);
        
        return ResponseEntity.badRequest().body(errorResponse);
      }
      
      try {
        // Check if evenement exists
        Evenement existingEvenement = evenementService.getEvenementById(id);
        if (existingEvenement == null) {
          RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
          HttpStatus.NOT_FOUND,
          String.format("Evenement not found with id: %s", id),
          null
          );
          return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
        
        Evenement evenement = dto.getEvenement();
        List<EvenementsStatut> evenementsStatuts = dto.getEvenementsStatuts();
        List<InscriptionEvenement> inscriptionEvenements = dto.getInscriptionEvenements();
        
        
        Evenement updatedEvenement = evenementService.updateFullEvenement(
            id, evenement, evenementsStatuts, inscriptionEvenements
        );
        
        RestResponse<Evenement> response = RestResponse.buildSuccessResponse(
            HttpStatus.OK,
            "Evenement and its details updated successfully (Atomic operation)",
            updatedEvenement
        );
        return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException ex) {
        RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
            HttpStatus.NOT_FOUND,
            String.format("Evenement not found with id: %s", id),
            null
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (DataIntegrityViolationException ex) {
        String message = String.format("A database error occurred during the transaction (e.g., constraint violation): %s", 
            ex.getRootCause() != null ? ex.getRootCause().getMessage() : ex.getMessage());
        RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
            HttpStatus.BAD_REQUEST,
            message,
            null
        );
        return ResponseEntity.badRequest().body(errorResponse);
      } catch (Exception ex) {
        RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            String.format("An unexpected error occurred while updating the evenement: %s", ex.getMessage()),
            null
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
      }
    }


	@Operation(
	    summary = "Delete evenement",

          description = "Delete an existing evenement and all its associated details. The operation is atomic: all or nothing."
      )
      @ApiResponses({
        @ApiResponse(
          responseCode = "200",
          description = "Evenement deleted successfully"
        ),
        @ApiResponse(
          responseCode = "404",
          description = "Evenement not found with the provided ID"
        ),
        @ApiResponse(
          responseCode = "500",
          description = "Internal server error"
        )
      })
      @DeleteMapping("/{id}")
      public ResponseEntity<RestResponse<Void>> deleteFullEvenement(
        @Parameter(description = "ID of the evenement to delete", required = true)
        @PathVariable Integer id
      ) {
        try {
          evenementService.deleteFullEvenement(id);
          return ResponseEntity.ok(
            RestResponse.buildSuccessResponse(
              HttpStatus.OK,
              "Evenement deleted successfully",
              null
            )
          );
        } catch (ResourceNotFoundException ex) {
          RestResponse<Void> errorResponse = RestResponse.buildErrorResponse(
            HttpStatus.NOT_FOUND,
            String.format("Evenement not found with id: %s", id),
            null
          );
          return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception ex) {
          RestResponse<Void> errorResponse = RestResponse.buildErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            String.format("Error while performing atomic deletion of evenement: %s", ex.getMessage()),
            null
          );
          return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
      } 

@Operation(
  summary = "Get evenementsStatuts attached with a evenement ID",
  description = "Retrieve a list of evenementsStatuts from a evenement item ID"
)
@ApiResponses({
  @ApiResponse(
    responseCode = "200",
    description = "EvenementsStatuts retrieved successfully",
    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))
  ),
  @ApiResponse(
    responseCode = "404",
    description = "Evenement not found with the provided ID"
  ),
  @ApiResponse(
    responseCode = "500",
    description = "Internal server error"
  )
})
@GetMapping("/{id}/evenementsstatuts")
public ResponseEntity<?> getEvenementsStatutsByEvenement(
  @Parameter(description = "ID of the evenement to retrieve", required = true)
  @PathVariable Integer id,
  @Parameter(description = "Page number (0-indexed)", required = false)
  @RequestParam(defaultValue = "0") int page,
  @Parameter(description = "Size of the page", required = false)
  @RequestParam(defaultValue = "10") int size,
  @Parameter(description = "Sort order", required = false)
  @RequestParam(defaultValue = "id,asc", required = false) String sortParam
) {
try {
  Evenement evenement = evenementService.getEvenementById(id);
  if (evenement == null) {
    RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
      HttpStatus.NOT_FOUND,
      String.format("Evenement not found with id: %s", id),
      null
    );
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
  }
  Sort sortObj = WebUtils.createSortObject(sortParam);
  Pageable pageable = PageRequest.of(page, size, sortObj);
  EvenementsStatutSearch object = new EvenementsStatutSearch();
  object.setIdevenementEvenements(evenement);
  
  Page<EvenementsStatut> evenementsStatutsData = evenementsstatutService.getAllEvenementsStatut(pageable, object);
  
  RestResponse<Page<EvenementsStatut>> response = RestResponse.buildSuccessResponse(
    HttpStatus.OK,
    "EvenementsStatuts retrieved successfully",
    evenementsStatutsData
  );
  return ResponseEntity.ok(response);
} catch (ResourceNotFoundException ex) {
  RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
    HttpStatus.NOT_FOUND,
    ex.getMessage(),
    null
  );
  return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
} catch (Exception ex) {
  RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
    HttpStatus.INTERNAL_SERVER_ERROR,
    String.format("Error while retrieving evenement: %s", ex.getMessage()),
    null
  );
  return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
}
}
@Operation(
  summary = "Get inscriptionEvenements attached with a evenement ID",
  description = "Retrieve a list of inscriptionEvenements from a evenement item ID"
)
@ApiResponses({
  @ApiResponse(
    responseCode = "200",
    description = "InscriptionEvenements retrieved successfully",
    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))
  ),
  @ApiResponse(
    responseCode = "404",
    description = "Evenement not found with the provided ID"
  ),
  @ApiResponse(
    responseCode = "500",
    description = "Internal server error"
  )
})
@GetMapping("/{id}/inscriptionevenements")
public ResponseEntity<?> getInscriptionEvenementsByEvenement(
  @Parameter(description = "ID of the evenement to retrieve", required = true)
  @PathVariable Integer id,
  @Parameter(description = "Page number (0-indexed)", required = false)
  @RequestParam(defaultValue = "0") int page,
  @Parameter(description = "Size of the page", required = false)
  @RequestParam(defaultValue = "10") int size,
  @Parameter(description = "Sort order", required = false)
  @RequestParam(defaultValue = "id,asc", required = false) String sortParam
) {
try {
  Evenement evenement = evenementService.getEvenementById(id);
  if (evenement == null) {
    RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
      HttpStatus.NOT_FOUND,
      String.format("Evenement not found with id: %s", id),
      null
    );
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
  }
  Sort sortObj = WebUtils.createSortObject(sortParam);
  Pageable pageable = PageRequest.of(page, size, sortObj);
  InscriptionEvenementSearch object = new InscriptionEvenementSearch();
  object.setIdevenementEvenements(evenement);
  
  Page<InscriptionEvenement> inscriptionEvenementsData = inscriptionevenementService.getAllInscriptionEvenement(pageable, object);
  
  RestResponse<Page<InscriptionEvenement>> response = RestResponse.buildSuccessResponse(
    HttpStatus.OK,
    "InscriptionEvenements retrieved successfully",
    inscriptionEvenementsData
  );
  return ResponseEntity.ok(response);
} catch (ResourceNotFoundException ex) {
  RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
    HttpStatus.NOT_FOUND,
    ex.getMessage(),
    null
  );
  return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
} catch (Exception ex) {
  RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
    HttpStatus.INTERNAL_SERVER_ERROR,
    String.format("Error while retrieving evenement: %s", ex.getMessage()),
    null
  );
  return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
}
}


}
