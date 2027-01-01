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
import org.example.sim.models.StatutEvenement;
import org.example.sim.models.dto.StatutEvenementSearch;
import org.springframework.web.bind.annotation.*;
import org.example.sim.services.interfaces.StatutEvenementService;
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
@RequestMapping("/statutevenements")
@Tag(name = "Statut evenement", description = "Statut evenement Management APIs")
public class StatutEvenementController  {
	private final StatutEvenementService statutevenementService;

	public StatutEvenementController(StatutEvenementService statutevenementService) {
	   this.statutevenementService = statutevenementService;
	}

	@Operation(
	    summary = "Retrieve all statut evenement",
	    description = "Get a paginated and sorted list of statut evenement items. Returns an empty list if no data is found."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the paginated list of statut evenement",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "204",
	        description = "No statut evenement found"
	    )
	})
	@GetMapping
	public ResponseEntity<RestResponse<Page<StatutEvenement>>> getAllStatutEvenements(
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
	    Page<StatutEvenement> statutevenements = statutevenementService.getAllStatutEvenement(pageable);
	
	    String message = "statut evenement retrieved successfully";
	
	    if(!statutevenements.hasContent()) {
	            message = "No statut evenement found";
	            throw new ResourceNotFoundException(message);
	    }
	
	    RestResponse<Page<StatutEvenement>> response = RestResponse.buildSuccessResponse(
	            HttpStatus.OK,
	            message,
	            statutevenements
	    );
	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	@Operation(
	    summary = "Retrieve all statut evenement",
	    description = "Get a paginated and sorted list of statut evenement items. Returns an empty list if no data is found."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the paginated list of statut evenement",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "204",
	        description = "No statut evenement found"
	    )
	})
	@PostMapping("/search")
	public ResponseEntity<RestResponse<Page<StatutEvenement>>> getAllStatutEvenements(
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
	    @RequestBody StatutEvenementSearch object) {
	
	    Sort sortObj = WebUtils.createSortObject(sortParam);
	    Pageable pageable = PageRequest.of(page, size, sortObj);
	    Page<StatutEvenement> statutevenements = statutevenementService.getAllStatutEvenement(pageable, object);
	
	    String message = "statut evenement retrieved successfully";
	
	    if(!statutevenements.hasContent()) {
	            message = "No statut evenement found";
	            throw new ResourceNotFoundException(message);
	    }
	
	    RestResponse<Page<StatutEvenement>> response = RestResponse.buildSuccessResponse(
	            HttpStatus.OK,
	            message,
	            statutevenements
	    );
	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	@Operation(
	    summary = "Get statut evenement by ID",
	    description = "Retrieve a specific statut evenement item by its ID"
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the statut evenement",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "404",
	        description = "Statut evenement not found with the provided ID"
	    )
	})
	@GetMapping("/{id}")
	public ResponseEntity<RestResponse<StatutEvenement>> getStatutEvenementById(
	    @Parameter(description = "ID of the statut evenement to retrieve", required = true)
	    @PathVariable Integer id
	) {
	    StatutEvenement statutevenement = statutevenementService.getStatutEvenementById(id);
	    RestResponse<StatutEvenement> response = RestResponse.buildSuccessResponse(HttpStatus.OK,
	            "statut evenement retrieved successfully", statutevenement);
	    return ResponseEntity.ok(response);
	}
	@Operation(
	     summary = "Export Statut evenement to CSV",
	     description = "Generate a CSV file from a provided list of Statut evenement objects."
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
	public ResponseEntity<byte[]> exportStatutEvenementToCsv(@RequestBody List<StatutEvenement> statutevenement) {
	  
	  String csvContent = statutevenementService.exportStatutEvenementToCSV(statutevenement);
	  
	  return ResponseEntity.ok()
	   .header("Content-Disposition", "attachment; filename=data.csv")
	   .contentType(org.springframework.http.MediaType.TEXT_PLAIN)
	   .body(csvContent.getBytes(java.nio.charset.StandardCharsets.UTF_8));
	}
 

	@Operation(
	    summary = "Create new statut evenement",
 
	    description = "Create a new statut evenement item with the provided information"
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "201",
	        description = "Statut evenement created successfully",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "400",
	        description = "Invalid statut evenement supplied"
	    )
	})
	@PostMapping
	public ResponseEntity<?> createStatutEvenement(
	    @Parameter(description = "Statut evenement object to be created", required = true)
	    @RequestBody @Valid StatutEvenement statutevenement
	    ,BindingResult bindingResult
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
	    StatutEvenement newStatutEvenement = statutevenementService.createStatutEvenement(statutevenement);
	    RestResponse<StatutEvenement> response = RestResponse.buildSuccessResponse(HttpStatus.CREATED,
	            "statut evenement created successfully", newStatutEvenement);
	    return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

 
	@Operation(
	    summary = "Update existing statut evenement",

	    description = "Update an existing statut evenement item with the provided information"
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Statut evenement updated successfully",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "404",
	        description = "Statut evenement not found with the provided ID"
	    ),
	    @ApiResponse(
	        responseCode = "400",
	        description = "Invalid statut evenement supplied"
	    )
	})
	@PutMapping("/{id}")
	public ResponseEntity<?> updateStatutEvenement(
	    @Parameter(description = "ID of the statut evenement to update", required = true)
	    @PathVariable Integer id,
	    @Parameter(description = "Updated statut evenement object", required = true)
	    @RequestBody @Valid StatutEvenement statutevenement
	    ,BindingResult bindingResult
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
	    StatutEvenement updateStatutEvenement = statutevenementService.updateStatutEvenement(id, statutevenement);
	    RestResponse<StatutEvenement> response = RestResponse.buildSuccessResponse(HttpStatus.OK,
	            "statut evenement updated successfully", updateStatutEvenement);
	    return ResponseEntity.ok(response);
	}


	@Operation(
	    summary = "Delete statut evenement",

	    description = "Delete a statut evenement item by its ID. Returns success even if statut evenement was already deleted."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Statut evenement deleted successfully or already deleted"
	    )
	})
	@DeleteMapping("/{id}")
	public ResponseEntity<RestResponse<Void>> deleteStatutEvenementById(
	    @Parameter(description = "ID of the statut evenement to delete", required = true)
	    @PathVariable Integer id
	) {
		try {
			statutevenementService.getStatutEvenementById(id);
			statutevenementService.deleteStatutEvenement(id);
			return ResponseEntity.ok(
				RestResponse.buildSuccessResponse(
					HttpStatus.OK,
					"statut evenement deleted successfully",
					null
				)
			);
		}catch (ResourceNotFoundException ex) {
			return ResponseEntity.ok(
				RestResponse.buildSuccessResponse(
					HttpStatus.OK,
					"statut evenement already deleted or does not exist",
					null
				)
			);
		}
	}



}
