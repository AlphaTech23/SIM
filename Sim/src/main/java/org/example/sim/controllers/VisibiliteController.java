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
import org.example.sim.models.Visibilite;
import org.example.sim.models.dto.VisibiliteSearch;
import org.springframework.web.bind.annotation.*;
import org.example.sim.services.interfaces.VisibiliteService;
import org.example.sim.services.interfaces.EvenementService;
import org.example.sim.models.dto.EvenementSearch;
import org.example.sim.models.Evenement;


import org.example.sim.models.dto.VisibiliteFullDto;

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
@RequestMapping("/visibilites")
@Tag(name = "Visibilite", description = "Visibilite Management APIs")
public class VisibiliteController  {
	private final VisibiliteService visibiliteService;
private final EvenementService evenementService;


	public VisibiliteController(VisibiliteService visibiliteService, EvenementService evenementService) {
	   this.visibiliteService = visibiliteService;
	this.evenementService = evenementService;
	
	}

	@Operation(
	    summary = "Retrieve all visibilite",
	    description = "Get a paginated and sorted list of visibilite items. Returns an empty list if no data is found."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the paginated list of visibilite",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "204",
	        description = "No visibilite found"
	    )
	})
	@GetMapping
	public ResponseEntity<RestResponse<Page<Visibilite>>> getAllVisibilites(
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
	    Page<Visibilite> visibilites = visibiliteService.getAllVisibilite(pageable);
	
	    String message = "visibilite retrieved successfully";
	
	    if(!visibilites.hasContent()) {
	            message = "No visibilite found";
	            throw new ResourceNotFoundException(message);
	    }
	
	    RestResponse<Page<Visibilite>> response = RestResponse.buildSuccessResponse(
	            HttpStatus.OK,
	            message,
	            visibilites
	    );
	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	@Operation(
	    summary = "Retrieve all visibilite",
	    description = "Get a paginated and sorted list of visibilite items. Returns an empty list if no data is found."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the paginated list of visibilite",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "204",
	        description = "No visibilite found"
	    )
	})
	@PostMapping("/search")
	public ResponseEntity<RestResponse<Page<Visibilite>>> getAllVisibilites(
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
	    @RequestBody VisibiliteSearch object) {
	
	    Sort sortObj = WebUtils.createSortObject(sortParam);
	    Pageable pageable = PageRequest.of(page, size, sortObj);
	    Page<Visibilite> visibilites = visibiliteService.getAllVisibilite(pageable, object);
	
	    String message = "visibilite retrieved successfully";
	
	    if(!visibilites.hasContent()) {
	            message = "No visibilite found";
	            throw new ResourceNotFoundException(message);
	    }
	
	    RestResponse<Page<Visibilite>> response = RestResponse.buildSuccessResponse(
	            HttpStatus.OK,
	            message,
	            visibilites
	    );
	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	@Operation(
	    summary = "Get visibilite by ID",
	    description = "Retrieve a specific visibilite item by its ID"
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the visibilite",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "404",
	        description = "Visibilite not found with the provided ID"
	    )
	})
	@GetMapping("/{id}")
	public ResponseEntity<RestResponse<Visibilite>> getVisibiliteById(
	    @Parameter(description = "ID of the visibilite to retrieve", required = true)
	    @PathVariable Integer id
	) {
	    Visibilite visibilite = visibiliteService.getVisibiliteById(id);
	    RestResponse<Visibilite> response = RestResponse.buildSuccessResponse(HttpStatus.OK,
	            "visibilite retrieved successfully", visibilite);
	    return ResponseEntity.ok(response);
	}
	@Operation(
	     summary = "Export Visibilite to CSV",
	     description = "Generate a CSV file from a provided list of Visibilite objects."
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
	public ResponseEntity<byte[]> exportVisibiliteToCsv(@RequestBody List<Visibilite> visibilite) {
	  
	  String csvContent = visibiliteService.exportVisibiliteToCSV(visibilite);
	  
	  return ResponseEntity.ok()
	   .header("Content-Disposition", "attachment; filename=data.csv")
	   .contentType(org.springframework.http.MediaType.TEXT_PLAIN)
	   .body(csvContent.getBytes(java.nio.charset.StandardCharsets.UTF_8));
	}
 

	@Operation(
	    summary = "Create new visibilite",

	    description = "Create a new visibilite and its details. The operation is atomic: all or nothing."
	)
	@ApiResponses({
	   @ApiResponse(
	     responseCode = "201",
	     description = "Visibilite created successfully",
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
	public ResponseEntity<?> createFullVisibilite(
	    @Parameter(description = "Visibilite object to be created with evenements{{#unless @last}}, {{/unless}}", required = true)
	    @RequestBody @Valid VisibiliteFullDto dto,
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
	    Visibilite visibilite = dto.getVisibilite();
	    List<Evenement> evenements = dto.getEvenements();
	    
	    Visibilite createdVisibilite = visibiliteService.createFullVisibilite(visibilite, evenements);
	    RestResponse<Visibilite> response = RestResponse.buildSuccessResponse(
	      HttpStatus.CREATED,
	      "Visibilite and its details created successfully (Atomic operation)",
	      createdVisibilite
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
	      String.format("An unexpected error occurred while creating the visibilite: %s", ex.getMessage()),
	      null
	    );
	    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
	  }
	}

 
	@Operation(
	    summary = "Update existing visibilite",

          description = "Update an existing visibilite and its details. The operation is atomic: all or nothing."
      )
      @ApiResponses({
      @ApiResponse(
      responseCode = "200",
      description = "Visibilite updated successfully",
      content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))
      ),
      @ApiResponse(
      responseCode = "404",
      description = "Visibilite not found with the provided ID"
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
    public ResponseEntity<?> updateFullVisibilite(
      @Parameter(description = "ID of the visibilite to update", required = true)
      @PathVariable Integer id,
      @Parameter(description = "Updated visibilite object with evenements{{#unless @last}}, {{/unless}}", required = true)
      @RequestBody @Valid VisibiliteFullDto dto,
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
        // Check if visibilite exists
        Visibilite existingVisibilite = visibiliteService.getVisibiliteById(id);
        if (existingVisibilite == null) {
          RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
          HttpStatus.NOT_FOUND,
          String.format("Visibilite not found with id: %s", id),
          null
          );
          return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        }
        
        Visibilite visibilite = dto.getVisibilite();
        List<Evenement> evenements = dto.getEvenements();
        
        
        Visibilite updatedVisibilite = visibiliteService.updateFullVisibilite(
            id, visibilite, evenements
        );
        
        RestResponse<Visibilite> response = RestResponse.buildSuccessResponse(
            HttpStatus.OK,
            "Visibilite and its details updated successfully (Atomic operation)",
            updatedVisibilite
        );
        return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException ex) {
        RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
            HttpStatus.NOT_FOUND,
            String.format("Visibilite not found with id: %s", id),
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
            String.format("An unexpected error occurred while updating the visibilite: %s", ex.getMessage()),
            null
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
      }
    }


	@Operation(
	    summary = "Delete visibilite",

          description = "Delete an existing visibilite and all its associated details. The operation is atomic: all or nothing."
      )
      @ApiResponses({
        @ApiResponse(
          responseCode = "200",
          description = "Visibilite deleted successfully"
        ),
        @ApiResponse(
          responseCode = "404",
          description = "Visibilite not found with the provided ID"
        ),
        @ApiResponse(
          responseCode = "500",
          description = "Internal server error"
        )
      })
      @DeleteMapping("/{id}")
      public ResponseEntity<RestResponse<Void>> deleteFullVisibilite(
        @Parameter(description = "ID of the visibilite to delete", required = true)
        @PathVariable Integer id
      ) {
        try {
          visibiliteService.deleteFullVisibilite(id);
          return ResponseEntity.ok(
            RestResponse.buildSuccessResponse(
              HttpStatus.OK,
              "Visibilite deleted successfully",
              null
            )
          );
        } catch (ResourceNotFoundException ex) {
          RestResponse<Void> errorResponse = RestResponse.buildErrorResponse(
            HttpStatus.NOT_FOUND,
            String.format("Visibilite not found with id: %s", id),
            null
          );
          return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception ex) {
          RestResponse<Void> errorResponse = RestResponse.buildErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            String.format("Error while performing atomic deletion of visibilite: %s", ex.getMessage()),
            null
          );
          return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
      } 

@Operation(
  summary = "Get evenements attached with a visibilite ID",
  description = "Retrieve a list of evenements from a visibilite item ID"
)
@ApiResponses({
  @ApiResponse(
    responseCode = "200",
    description = "Evenements retrieved successfully",
    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RestResponse.class))
  ),
  @ApiResponse(
    responseCode = "404",
    description = "Visibilite not found with the provided ID"
  ),
  @ApiResponse(
    responseCode = "500",
    description = "Internal server error"
  )
})
@GetMapping("/{id}/evenements")
public ResponseEntity<?> getEvenementsByVisibilite(
  @Parameter(description = "ID of the visibilite to retrieve", required = true)
  @PathVariable Integer id,
  @Parameter(description = "Page number (0-indexed)", required = false)
  @RequestParam(defaultValue = "0") int page,
  @Parameter(description = "Size of the page", required = false)
  @RequestParam(defaultValue = "10") int size,
  @Parameter(description = "Sort order", required = false)
  @RequestParam(defaultValue = "id,asc", required = false) String sortParam
) {
try {
  Visibilite visibilite = visibiliteService.getVisibiliteById(id);
  if (visibilite == null) {
    RestResponse<String> errorResponse = RestResponse.buildErrorResponse(
      HttpStatus.NOT_FOUND,
      String.format("Visibilite not found with id: %s", id),
      null
    );
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
  }
  Sort sortObj = WebUtils.createSortObject(sortParam);
  Pageable pageable = PageRequest.of(page, size, sortObj);
  EvenementSearch object = new EvenementSearch();
  object.setIdvisibiliteVisibilites(visibilite);
  
  Page<Evenement> evenementsData = evenementService.getAllEvenement(pageable, object);
  
  RestResponse<Page<Evenement>> response = RestResponse.buildSuccessResponse(
    HttpStatus.OK,
    "Evenements retrieved successfully",
    evenementsData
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
    String.format("Error while retrieving visibilite: %s", ex.getMessage()),
    null
  );
  return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
}
}


}
