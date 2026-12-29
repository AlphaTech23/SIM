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
import org.example.sim.models.InscriptionEvenement;
import org.example.sim.models.dto.InscriptionEvenementSearch;
import org.springframework.web.bind.annotation.*;
import org.example.sim.services.interfaces.InscriptionEvenementService;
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
@RequestMapping("/inscriptionevenements")
@Tag(name = "Inscription evenement", description = "Inscription evenement Management APIs")
public class InscriptionEvenementController  {
	private final InscriptionEvenementService inscriptionevenementService;

	public InscriptionEvenementController(InscriptionEvenementService inscriptionevenementService) {
	   this.inscriptionevenementService = inscriptionevenementService;
	}

	@Operation(
	    summary = "Retrieve all inscription evenement",
	    description = "Get a paginated and sorted list of inscription evenement items. Returns an empty list if no data is found."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the paginated list of inscription evenement",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "204",
	        description = "No inscription evenement found"
	    )
	})
	@GetMapping
	public ResponseEntity<RestResponse<Page<InscriptionEvenement>>> getAllInscriptionEvenements(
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
	    Page<InscriptionEvenement> inscriptionevenements = inscriptionevenementService.getAllInscriptionEvenement(pageable);
	
	    String message = "inscription evenement retrieved successfully";
	
	    if(!inscriptionevenements.hasContent()) {
	            message = "No inscription evenement found";
	            throw new ResourceNotFoundException(message);
	    }
	
	    RestResponse<Page<InscriptionEvenement>> response = RestResponse.buildSuccessResponse(
	            HttpStatus.OK,
	            message,
	            inscriptionevenements
	    );
	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	@Operation(
	    summary = "Retrieve all inscription evenement",
	    description = "Get a paginated and sorted list of inscription evenement items. Returns an empty list if no data is found."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the paginated list of inscription evenement",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "204",
	        description = "No inscription evenement found"
	    )
	})
	@PostMapping("/search")
	public ResponseEntity<RestResponse<Page<InscriptionEvenement>>> getAllInscriptionEvenements(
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
	    @RequestBody InscriptionEvenementSearch object) {
	
	    Sort sortObj = WebUtils.createSortObject(sortParam);
	    Pageable pageable = PageRequest.of(page, size, sortObj);
	    Page<InscriptionEvenement> inscriptionevenements = inscriptionevenementService.getAllInscriptionEvenement(pageable, object);
	
	    String message = "inscription evenement retrieved successfully";
	
	    if(!inscriptionevenements.hasContent()) {
	            message = "No inscription evenement found";
	            throw new ResourceNotFoundException(message);
	    }
	
	    RestResponse<Page<InscriptionEvenement>> response = RestResponse.buildSuccessResponse(
	            HttpStatus.OK,
	            message,
	            inscriptionevenements
	    );
	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	@Operation(
	    summary = "Get inscription evenement by ID",
	    description = "Retrieve a specific inscription evenement item by its ID"
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the inscription evenement",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "404",
	        description = "Inscription evenement not found with the provided ID"
	    )
	})
	@GetMapping("/{id}")
	public ResponseEntity<RestResponse<InscriptionEvenement>> getInscriptionEvenementById(
	    @Parameter(description = "ID of the inscription evenement to retrieve", required = true)
	    @PathVariable Integer id
	) {
	    InscriptionEvenement inscriptionevenement = inscriptionevenementService.getInscriptionEvenementById(id);
	    RestResponse<InscriptionEvenement> response = RestResponse.buildSuccessResponse(HttpStatus.OK,
	            "inscription evenement retrieved successfully", inscriptionevenement);
	    return ResponseEntity.ok(response);
	}
	@Operation(
	     summary = "Export Inscription evenement to CSV",
	     description = "Generate a CSV file from a provided list of Inscription evenement objects."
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
	public ResponseEntity<byte[]> exportInscriptionEvenementToCsv(@RequestBody List<InscriptionEvenement> inscriptionevenement) {
	  
	  String csvContent = inscriptionevenementService.exportInscriptionEvenementToCSV(inscriptionevenement);
	  
	  return ResponseEntity.ok()
	   .header("Content-Disposition", "attachment; filename=data.csv")
	   .contentType(org.springframework.http.MediaType.TEXT_PLAIN)
	   .body(csvContent.getBytes(java.nio.charset.StandardCharsets.UTF_8));
	}
 

	@Operation(
	    summary = "Create new inscription evenement",
 
	    description = "Create a new inscription evenement item with the provided information"
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "201",
	        description = "Inscription evenement created successfully",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "400",
	        description = "Invalid inscription evenement supplied"
	    )
	})
	@PostMapping
	public ResponseEntity<?> createInscriptionEvenement(
	    @Parameter(description = "Inscription evenement object to be created", required = true)
	    @RequestBody @Valid InscriptionEvenement inscriptionevenement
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
	    InscriptionEvenement newInscriptionEvenement = inscriptionevenementService.createInscriptionEvenement(inscriptionevenement);
	    RestResponse<InscriptionEvenement> response = RestResponse.buildSuccessResponse(HttpStatus.CREATED,
	            "inscription evenement created successfully", newInscriptionEvenement);
	    return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

 
	@Operation(
	    summary = "Update existing inscription evenement",

	    description = "Update an existing inscription evenement item with the provided information"
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Inscription evenement updated successfully",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "404",
	        description = "Inscription evenement not found with the provided ID"
	    ),
	    @ApiResponse(
	        responseCode = "400",
	        description = "Invalid inscription evenement supplied"
	    )
	})
	@PutMapping("/{id}")
	public ResponseEntity<?> updateInscriptionEvenement(
	    @Parameter(description = "ID of the inscription evenement to update", required = true)
	    @PathVariable Integer id,
	    @Parameter(description = "Updated inscription evenement object", required = true)
	    @RequestBody @Valid InscriptionEvenement inscriptionevenement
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
	    InscriptionEvenement updateInscriptionEvenement = inscriptionevenementService.updateInscriptionEvenement(id, inscriptionevenement);
	    RestResponse<InscriptionEvenement> response = RestResponse.buildSuccessResponse(HttpStatus.OK,
	            "inscription evenement updated successfully", updateInscriptionEvenement);
	    return ResponseEntity.ok(response);
	}


	@Operation(
	    summary = "Delete inscription evenement",

	    description = "Delete a inscription evenement item by its ID. Returns success even if inscription evenement was already deleted."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Inscription evenement deleted successfully or already deleted"
	    )
	})
	@DeleteMapping("/{id}")
	public ResponseEntity<RestResponse<Void>> deleteInscriptionEvenementById(
	    @Parameter(description = "ID of the inscription evenement to delete", required = true)
	    @PathVariable Integer id
	) {
		try {
			inscriptionevenementService.getInscriptionEvenementById(id);
			inscriptionevenementService.deleteInscriptionEvenement(id);
			return ResponseEntity.ok(
				RestResponse.buildSuccessResponse(
					HttpStatus.OK,
					"inscription evenement deleted successfully",
					null
				)
			);
		}catch (ResourceNotFoundException ex) {
			return ResponseEntity.ok(
				RestResponse.buildSuccessResponse(
					HttpStatus.OK,
					"inscription evenement already deleted or does not exist",
					null
				)
			);
		}
	}



}
