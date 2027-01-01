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
import org.example.sim.models.EvenementsStatut;
import org.example.sim.models.dto.EvenementsStatutSearch;
import org.springframework.web.bind.annotation.*;
import org.example.sim.services.interfaces.EvenementsStatutService;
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
@RequestMapping("/evenementsstatuts")
@Tag(name = "Evenements statut", description = "Evenements statut Management APIs")
public class EvenementsStatutController  {
	private final EvenementsStatutService evenementsstatutService;

	public EvenementsStatutController(EvenementsStatutService evenementsstatutService) {
	   this.evenementsstatutService = evenementsstatutService;
	}

	@Operation(
	    summary = "Retrieve all evenements statut",
	    description = "Get a paginated and sorted list of evenements statut items. Returns an empty list if no data is found."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the paginated list of evenements statut",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "204",
	        description = "No evenements statut found"
	    )
	})
	@GetMapping
	public ResponseEntity<RestResponse<Page<EvenementsStatut>>> getAllEvenementsStatuts(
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
	    Page<EvenementsStatut> evenementsstatuts = evenementsstatutService.getAllEvenementsStatut(pageable);
	
	    String message = "evenements statut retrieved successfully";
	
	    if(!evenementsstatuts.hasContent()) {
	            message = "No evenements statut found";
	            throw new ResourceNotFoundException(message);
	    }
	
	    RestResponse<Page<EvenementsStatut>> response = RestResponse.buildSuccessResponse(
	            HttpStatus.OK,
	            message,
	            evenementsstatuts
	    );
	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	@Operation(
	    summary = "Retrieve all evenements statut",
	    description = "Get a paginated and sorted list of evenements statut items. Returns an empty list if no data is found."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the paginated list of evenements statut",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "204",
	        description = "No evenements statut found"
	    )
	})
	@PostMapping("/search")
	public ResponseEntity<RestResponse<Page<EvenementsStatut>>> getAllEvenementsStatuts(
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
	    @RequestBody EvenementsStatutSearch object) {
	
	    Sort sortObj = WebUtils.createSortObject(sortParam);
	    Pageable pageable = PageRequest.of(page, size, sortObj);
	    Page<EvenementsStatut> evenementsstatuts = evenementsstatutService.getAllEvenementsStatut(pageable, object);
	
	    String message = "evenements statut retrieved successfully";
	
	    if(!evenementsstatuts.hasContent()) {
	            message = "No evenements statut found";
	            throw new ResourceNotFoundException(message);
	    }
	
	    RestResponse<Page<EvenementsStatut>> response = RestResponse.buildSuccessResponse(
	            HttpStatus.OK,
	            message,
	            evenementsstatuts
	    );
	    return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	@Operation(
	    summary = "Get evenements statut by ID",
	    description = "Retrieve a specific evenements statut item by its ID"
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Successfully retrieved the evenements statut",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "404",
	        description = "Evenements statut not found with the provided ID"
	    )
	})
	@GetMapping("/{id}")
	public ResponseEntity<RestResponse<EvenementsStatut>> getEvenementsStatutById(
	    @Parameter(description = "ID of the evenements statut to retrieve", required = true)
	    @PathVariable Integer id
	) {
	    EvenementsStatut evenementsstatut = evenementsstatutService.getEvenementsStatutById(id);
	    RestResponse<EvenementsStatut> response = RestResponse.buildSuccessResponse(HttpStatus.OK,
	            "evenements statut retrieved successfully", evenementsstatut);
	    return ResponseEntity.ok(response);
	}
	@Operation(
	     summary = "Export Evenements statut to CSV",
	     description = "Generate a CSV file from a provided list of Evenements statut objects."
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
	public ResponseEntity<byte[]> exportEvenementsStatutToCsv(@RequestBody List<EvenementsStatut> evenementsstatut) {
	  
	  String csvContent = evenementsstatutService.exportEvenementsStatutToCSV(evenementsstatut);
	  
	  return ResponseEntity.ok()
	   .header("Content-Disposition", "attachment; filename=data.csv")
	   .contentType(org.springframework.http.MediaType.TEXT_PLAIN)
	   .body(csvContent.getBytes(java.nio.charset.StandardCharsets.UTF_8));
	}
 

	@Operation(
	    summary = "Create new evenements statut",
 
	    description = "Create a new evenements statut item with the provided information"
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "201",
	        description = "Evenements statut created successfully",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "400",
	        description = "Invalid evenements statut supplied"
	    )
	})
	@PostMapping
	public ResponseEntity<?> createEvenementsStatut(
	    @Parameter(description = "Evenements statut object to be created", required = true)
	    @RequestBody @Valid EvenementsStatut evenementsstatut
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
	    EvenementsStatut newEvenementsStatut = evenementsstatutService.createEvenementsStatut(evenementsstatut);
	    RestResponse<EvenementsStatut> response = RestResponse.buildSuccessResponse(HttpStatus.CREATED,
	            "evenements statut created successfully", newEvenementsStatut);
	    return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}

 
	@Operation(
	    summary = "Update existing evenements statut",

	    description = "Update an existing evenements statut item with the provided information"
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Evenements statut updated successfully",
	        content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))
	    ),
	    @ApiResponse(
	        responseCode = "404",
	        description = "Evenements statut not found with the provided ID"
	    ),
	    @ApiResponse(
	        responseCode = "400",
	        description = "Invalid evenements statut supplied"
	    )
	})
	@PutMapping("/{id}")
	public ResponseEntity<?> updateEvenementsStatut(
	    @Parameter(description = "ID of the evenements statut to update", required = true)
	    @PathVariable Integer id,
	    @Parameter(description = "Updated evenements statut object", required = true)
	    @RequestBody @Valid EvenementsStatut evenementsstatut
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
	    EvenementsStatut updateEvenementsStatut = evenementsstatutService.updateEvenementsStatut(id, evenementsstatut);
	    RestResponse<EvenementsStatut> response = RestResponse.buildSuccessResponse(HttpStatus.OK,
	            "evenements statut updated successfully", updateEvenementsStatut);
	    return ResponseEntity.ok(response);
	}


	@Operation(
	    summary = "Delete evenements statut",

	    description = "Delete a evenements statut item by its ID. Returns success even if evenements statut was already deleted."
	)
	@ApiResponses({
	    @ApiResponse(
	        responseCode = "200",
	        description = "Evenements statut deleted successfully or already deleted"
	    )
	})
	@DeleteMapping("/{id}")
	public ResponseEntity<RestResponse<Void>> deleteEvenementsStatutById(
	    @Parameter(description = "ID of the evenements statut to delete", required = true)
	    @PathVariable Integer id
	) {
		try {
			evenementsstatutService.getEvenementsStatutById(id);
			evenementsstatutService.deleteEvenementsStatut(id);
			return ResponseEntity.ok(
				RestResponse.buildSuccessResponse(
					HttpStatus.OK,
					"evenements statut deleted successfully",
					null
				)
			);
		}catch (ResourceNotFoundException ex) {
			return ResponseEntity.ok(
				RestResponse.buildSuccessResponse(
					HttpStatus.OK,
					"evenements statut already deleted or does not exist",
					null
				)
			);
		}
	}



}
