package pluralis.conseil.crudStructure.api.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import pluralis.conseil.crudStructure.api.models.LoginDto;
import pluralis.conseil.crudStructure.api.models.Response;
import pluralis.conseil.crudStructure.api.models.TokenReponseDto;
import pluralis.conseil.crudStructure.api.models.UserDto;
import pluralis.conseil.crudStructure.config.UserAuthenticationProvider;
import pluralis.conseil.crudStructure.exceptions.AccountLockedException;
import pluralis.conseil.crudStructure.exceptions.NotFoundException;
import pluralis.conseil.crudStructure.services.interfaces.UserService;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("users")
@RequiredArgsConstructor
@CrossOrigin("*")
public class UserRestController {
    private final UserService service;
    private final UserAuthenticationProvider userAuthenticationProvider;


    @Operation(summary = "Authentification pour l'utilisateur")
    @ApiResponses(value = {@ApiResponse(responseCode = "201", description = "Success"), @ApiResponse(responseCode = "400", description = "Request sent by the client was syntactically incorrect"), @ApiResponse(responseCode = "500", description = "Internal server error during request processing")})
    @PostMapping("/login")
    public Response<Object> authenticate(@RequestBody LoginDto loginUserDto) {
        try{
            UserDto dto = service.login(loginUserDto);

            if (!dto.getActive()) return Response.accountLocked().setMessage("Vous n'avez plus access au logiciel");

            var tokenDto = TokenReponseDto.builder()
                    .token(userAuthenticationProvider.createToken(dto))
                    .userId(dto.getId())
                    .name(dto.getName())
                    .username(loginUserDto.getEmail())
                    .roles(new ArrayList<>())
                    .build();

            return Response.ok().setPayload(tokenDto).setMessage("Utilisateur authentifie");
        } catch (NotFoundException ex) {
            return Response.invalidCredentials().setMessage(ex.getMessage());
        }catch (AccountLockedException ex) {
            return Response.accountLocked().setMessage(ex.getMessage());
        }catch (Exception ex){
            return Response.exception().setMessage(ex.getMessage());
        }
    }

    @Operation(summary = "Inscription pour l'utilisateur")
    @ApiResponses(value = {@ApiResponse(responseCode = "201", description = "Success"), @ApiResponse(responseCode = "400", description = "Request sent by the client was syntactically incorrect"), @ApiResponse(responseCode = "500", description = "Internal server error during request processing")})
    @PostMapping("/register")
    public Response<Object> register(@RequestBody UserDto userDto) {
        try{
            UserDto dto = service.create(userDto);
            return Response.ok().setPayload(dto).setMessage("Inscription reussie");
        } catch (Exception ex){
            return Response.exception().setMessage(ex.getMessage());
        }
    }



    @Operation(summary = "Modification d'un compte utilisateur")
    @PutMapping("/update/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Response<Object> update(@Parameter(name = "id") @PathVariable("id") Long id, @RequestBody UserDto userDto) {
        userDto.setId(id);
        try {
            var entity_database = service.getByLogin(userDto.getLogin());
            if (entity_database!=null && !Objects.equals(entity_database.getId(), id)) return Response.duplicateReference().setMessage("L'identifiant `"+userDto.getLogin()+"' n'est pas disponible");
            var dto = service.update(userDto);
            return Response.ok().setPayload(dto).setMessage("Utilisateur modifié");
        } catch (Exception ex) {
            return Response.badRequest().setMessage(ex.getMessage());
        }
    }

    @Operation(summary = "Recupere l'utilisateur connecte")
    @ApiResponses(value = {@ApiResponse(responseCode = "200"), @ApiResponse(responseCode = "400"), @ApiResponse(responseCode = "404"), @ApiResponse(responseCode = "500")})
    @GetMapping("/me")
    public Response<Object> getMe(@AuthenticationPrincipal UserDto dto) {
        try {
            var me = service.getByLogin(dto.getLogin());
            if (me!=null)
                return Response.ok().setPayload(me).setMessage("Utilisateur connecte");
            else
                return Response.notFound().setMessage("Utilisateur non trouve");
        }catch (Exception ex){
            return Response.exception().setMessage(ex);
        }
    }


    @Operation(summary = "Lister tout les utilisateurs", description = "Cet uri prend des parametres de filtre et de page et retourn la page correspondante")
    @ApiResponses(value = {@ApiResponse(responseCode = "200"), @ApiResponse(responseCode = "500")})
    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public Response<Object> getAllUsers(@RequestParam Map<String, String> searchParams, Pageable pageable) {
        var page = service.getAll(searchParams, pageable);
        Response.PageMetadata metadata = Response.PageMetadata.builder().number(page.getNumber()).totalElements(page.getTotalElements()).size(page.getSize()).totalPages(page.getTotalPages()).build();
        return Response.ok().setPayload(page.getContent()).setMetadata(metadata);
    }


    @Operation(summary = "Supprimer un compte utilisateur")
    @ApiResponses(value = {@ApiResponse(responseCode = "204"), @ApiResponse(responseCode = "400"), @ApiResponse(responseCode = "404"), @ApiResponse(responseCode = "500")})
    @DeleteMapping("/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable("id") Long id) {
        try {
            service.delete(id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
