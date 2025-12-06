package pluralis.conseil.crudStructure.api.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pluralis.conseil.crudStructure.api.models.Response;
import pluralis.conseil.crudStructure.api.models.TransactionDto;
import pluralis.conseil.crudStructure.services.interfaces.TransactionService;

import java.util.Map;

@RestController
@RequestMapping("transactions")
@RequiredArgsConstructor
@CrossOrigin("*")
public class TransactionRestController {
    private final TransactionService service;


    @Operation(summary = "Creer une transaction")
    @ApiResponses(value = {@ApiResponse(responseCode = "201", description = "Success"), @ApiResponse(responseCode = "400", description = "Request sent by the client was syntactically incorrect"), @ApiResponse(responseCode = "500", description = "Internal server error during request processing")})
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public Response<Object> createTache(@RequestBody TransactionDto transactionDto) {
        try {
            var dto = service.create(transactionDto);
            return Response.ok().setPayload(dto).setMessage("Transaction créée");
        } catch (Exception ex) {
            return Response.badRequest().setMessage(ex.getMessage());
        }
    }


    @Operation(summary = "Modifier une transaction")
    @PutMapping("/update/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Response<Object> updateTache(@Parameter(name = "id") @PathVariable("id") Long id, @RequestBody TransactionDto transactionDto) {
        transactionDto.setId(id);
        try {
            var dto = service.update(transactionDto);
            return Response.ok().setPayload(dto).setMessage("Transaction modifiée");
        } catch (Exception ex) {
            return Response.badRequest().setMessage(ex.getMessage());
        }
    }

    @Operation(summary = "Recuperer une transaction")
    @ApiResponses(value = {@ApiResponse(responseCode = "200"), @ApiResponse(responseCode = "400"), @ApiResponse(responseCode = "404"), @ApiResponse(responseCode = "500")})
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Response<Object> getTache(@Parameter @PathVariable Long id) {
        try {
            var dto = service.get(id);
            return Response.ok().setPayload(dto).setMessage("Transaction trouvée");
        } catch (Exception ex) {
            return Response.badRequest().setMessage(ex.getMessage());
        }
    }

    @Operation(summary = "Lister toutes les transactions")
    @ApiResponses(value = {@ApiResponse(responseCode = "200"), @ApiResponse(responseCode = "500")})
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public Response<Object> getAllTaches(@RequestParam Map<String, String> searchParams, Pageable pageable) {
        var page = service.getAll(searchParams, pageable);
        Response.PageMetadata metadata = Response.PageMetadata.builder().number(page.getNumber()).totalElements(page.getTotalElements()).size(page.getSize()).totalPages(page.getTotalPages()).build();
        return Response.ok().setPayload(page.getContent()).setMetadata(metadata);
    }


    @Operation(summary = "Supprimer une transaction")
    @ApiResponses(value = {@ApiResponse(responseCode = "204"), @ApiResponse(responseCode = "400"), @ApiResponse(responseCode = "404"), @ApiResponse(responseCode = "500")})
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        try {
            service.delete(id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
