package com.developer.gabiback.log;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class LogSanitizer {

    private final ObjectMapper objectMapper;

    // Lista de campos que serão mascarados (em minúsculo)
    private static final Set<String> CAMPOS_SENSIVEIS = Set.of(
            "senha", "password", "senhaatual", "novasenha",
            "confirmarsenha", "token", "secret", "authorization"
    );

    public String sanitizarArgumentos(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }

        List<Object> argsFiltrados = new ArrayList<>();
        for (Object arg : args) {
            if (arg == null) {
                argsFiltrados.add(null);
            } else if (arg instanceof MultipartFile file) {
                argsFiltrados.add("Arquivo: " + file.getOriginalFilename());
            } else if (arg instanceof ServletRequest || arg instanceof ServletResponse || arg instanceof Jwt) {
                // Ignora objetos de infraestrutura/segurança para evitar erro de serialização
                continue;
            } else {
                argsFiltrados.add(arg);
            }
        }

        try {
            JsonNode rootNode = objectMapper.valueToTree(argsFiltrados);
            mascararNo(rootNode);
            return objectMapper.writeValueAsString(rootNode);
        } catch (Exception e) {
            return "[Erro ao serializar parâmetros: " + e.getMessage() + "]";
        }
    }

    private void mascararNo(JsonNode node) {
        if (node == null) return;

        if (node.isObject()) {
            ObjectNode objectNode = (ObjectNode) node;
            objectNode.fieldNames().forEachRemaining(campo -> {
                if (CAMPOS_SENSIVEIS.contains(campo.toLowerCase())) {
                    objectNode.put(campo, "***");
                } else {
                    mascararNo(objectNode.get(campo));
                }
            });
        } else if (node.isArray()) {
            for (JsonNode item : node) {
                mascararNo(item);
            }
        }
    }
}