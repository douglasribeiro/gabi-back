package com.developer.gabiback.controller;

import com.developer.gabiback.dto.AlterarStatusRequest;
import com.developer.gabiback.dto.DisputasCompletaDto;
import com.developer.gabiback.entity.Filtro;
import com.developer.gabiback.service.KeycloakAuthService;
import com.developer.gabiback.service.ReadServiceImpl;
import com.developer.gabiback.dto.DisputasDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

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

    @PostMapping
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
    public ResponseEntity<List<DisputasCompletaDto>> getList(
            @RequestParam(defaultValue = "id") String orderBy,
            @RequestParam(defaultValue = "ASC") String direction) {
        List<DisputasCompletaDto> list = readService.getList(orderBy, direction);
        return ResponseEntity.ok(list);
    }

    @PostMapping("/upload")
    public ResponseEntity<List<DisputasDto>> fazerUploadCSV(@RequestParam("file") MultipartFile file) {

        return ResponseEntity.ok(readService.readCsv(file));
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> alterarStatus(
            @PathVariable Long id,
            @RequestBody AlterarStatusRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String username = jwt.getClaimAsString("preferred_username");

        if (!keycloakAuthService.validarSenha(username, request.senha())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Senha do Keycloak incorreta.");
        }

        readService.atualizarStatus(id, request.novoStatus());
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> alterarDisputa(
            @PathVariable Long id,
            @RequestBody DisputasDto disputadto) {
    	readService.salvaRegistro(id, disputadto);
        return ResponseEntity.ok().build();
    }
    
}
