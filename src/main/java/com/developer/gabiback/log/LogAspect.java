package com.developer.gabiback.log;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.developer.gabiback.entity.LogAuditoriaEntity;
import com.developer.gabiback.service.LogAuditoriaService;

import java.time.LocalDateTime;
import java.util.Arrays;

@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final LogAuditoriaService logAuditoriaService;
    private final LogSanitizer logSanitizer; 

    @Around("@annotation(logAuditoria)")
    public Object registrarLog(ProceedingJoinPoint joinPoint, LogAuditoria logAuditoria) throws Throwable {
        long inicio = System.currentTimeMillis();

        String usuario = getUsuarioLogado();
        String classe = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String metodoNome = joinPoint.getSignature().getName();
        String metodoCompleto = classe + "." + metodoNome;
        //String argumentos = Arrays.toString(joinPoint.getArgs());
        //String acao = logAuditoria.acao().isEmpty() ? metodoNome : logAuditoria.acao();
        String argumentos = logSanitizer.sanitizarArgumentos(joinPoint.getArgs());
        String acao = logAuditoria.acao().isEmpty() ? metodoNome : logAuditoria.acao();


        try {
            Object resultado = joinPoint.proceed();
            long tempoMs = System.currentTimeMillis() - inicio;

            logAuditoriaService.salvar(LogAuditoriaEntity.builder()
                    .usuario(usuario)
                    .acao(acao)
                    .metodo(metodoCompleto)
                    .parametros(argumentos)
                    .status("SUCESSO")
                    .tempoExecucaoMs(tempoMs)
                    .dataHora(LocalDateTime.now())
                    .build());

            return resultado;
        } catch (Exception ex) {
            long tempoMs = System.currentTimeMillis() - inicio;

            logAuditoriaService.salvar(LogAuditoriaEntity.builder()
                    .usuario(usuario)
                    .acao(acao)
                    .metodo(metodoCompleto)
                    .parametros(argumentos)
                    .status("ERRO")
                    .detalheErro(ex.getMessage())
                    .tempoExecucaoMs(tempoMs)
                    .dataHora(LocalDateTime.now())
                    .build());

            throw ex;
        }
    }

    private String getUsuarioLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            String username = jwt.getClaimAsString("preferred_username");
            return username != null ? username : "desconhecido";
        }
        return "anonimo";
    }
}