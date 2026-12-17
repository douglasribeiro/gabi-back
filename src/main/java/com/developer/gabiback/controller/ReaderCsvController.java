package com.developer.gabiback.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.developer.gabiback.dto.AlterarStatusRequest;
import com.developer.gabiback.dto.DisputasCompletaDto;
import com.developer.gabiback.dto.DisputasDto;
import com.developer.gabiback.entity.Filtro;
import com.developer.gabiback.log.LogAuditoria;
import com.developer.gabiback.service.KeycloakAuthService;
import com.developer.gabiback.service.ReadServiceImpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/read")
@RequiredArgsConstructor
public class ReaderCsvController {

    private final ReadServiceImpl readService;
    private final KeycloakAuthService keycloakAuthService;

    @GetMapping("/on")
    public String estaOn() {
        log.info("O serviço de leitura do arquivo CSV esta no ar.");
        return "O serviço de leitura do arquivo CSV esta no ar.";
    }
    
    @GetMapping("/usuario-logado")
    public String getUsuarioLogado(@AuthenticationPrincipal Jwt jwt) {
        // Retorna o login/username (ex: "joao.silva")
        String username = jwt.getClaimAsString("preferred_username");
        
        // Retorna o nome completo (ex: "João da Silva")
        String nomeCompleto = jwt.getClaimAsString("name");

        return "Login: " + username + " | Nome: " + nomeCompleto;
    }

    @PostMapping
    @LogAuditoria(acao = "Lista de disputas com filtro " )
    public ResponseEntity<List<DisputasCompletaDto>> getListFilter(@RequestBody Filtro filtro){
        List<DisputasCompletaDto> lista = readService.getListFilter(filtro);
        return ResponseEntity.ok(lista);
    }

//    @GetMapping
//    public ResponseEntity<List<DisputasCompletaDto>> readCsv(){
//
//        return ResponseEntity.ok(readService.getList());
//    }

    @GetMapping
    @LogAuditoria(acao = "Lista completa de disputas.")
    public ResponseEntity<List<DisputasCompletaDto>> getList(
            @RequestParam(defaultValue = "id") String orderBy,
            @RequestParam(defaultValue = "ASC") String direction) {
        List<DisputasCompletaDto> list = readService.getList(orderBy, direction);
        return ResponseEntity.ok(list);
    }

    @PostMapping("/upload")
    @LogAuditoria(acao = "Uploaad de arquivo CSV")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<DisputasDto>> fazerUploadCSV(@RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(readService.readCsv(file));
    }
    
    @PatchMapping("/{id}/status")
    @LogAuditoria(acao = "Alteração de status ")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> alterarStatus(
            @PathVariable Long id,
            @RequestBody AlterarStatusRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String username = jwt.getClaimAsString("preferred_username");

        if (!keycloakAuthService.validarSenha(username, request.senha())) {
        	throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Senha do Keycloak incorreta.");
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body("Senha do Keycloak incorreta.");
            
        }

        readService.atualizarStatus(id, request.novoStatus());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}")
    @LogAuditoria(acao = "Alteração de disputas.")
    public ResponseEntity<?> alterarDisputa(
            @PathVariable Long id,
            @RequestBody DisputasDto disputadto) {
    	readService.salvaRegistro(id, disputadto);
        return ResponseEntity.ok().build();
    }
    
}
