package com.developer.gabiback.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.developer.gabiback.entity.LogAuditoriaEntity;
import com.developer.gabiback.repository.LogAuditoriaRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogAuditoriaService {

	private final LogAuditoriaRepository repository;

    @Value("${auditoria.retencao.dias}")
    private int diasRetencao;

    @Async("auditoriaExecutor")
    @Transactional
    public void salvar(LogAuditoriaEntity registro) {
        try {
            repository.save(registro);
        } catch (Exception e) {
            log.error("Falha ao persistir log de auditoria no banco: {}", e.getMessage());
        }
    }

    // Executa todos os dias às 03:00:00 (seg min hora dia mês dia-da-semana)
    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void limparLogsAntigos() {
        LocalDateTime dataLimite = LocalDateTime.now().minusDays(diasRetencao);
        int quantidadeRemovida = repository.deletarLogsAnterioresA(dataLimite);

        if (quantidadeRemovida > 0) {
            log.info("Limpeza de auditoria concluída: {} logs anteriores a {} foram removidos.",
                    quantidadeRemovida, dataLimite);
        }
    }
}