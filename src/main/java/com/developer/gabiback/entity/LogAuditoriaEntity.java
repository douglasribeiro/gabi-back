package com.developer.gabiback.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "log_auditoria", indexes = {
	    @Index(name = "idx_log_auditoria_data_hora", columnList = "data_hora")
	})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogAuditoriaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String usuario;

    @Column(nullable = false, length = 150)
    private String acao;

    @Column(nullable = false, length = 150)
    private String metodo;

    @Column(columnDefinition = "TEXT")
    private String parametros;

    @Column(nullable = false, length = 20)
    private String status; // "SUCESSO" ou "ERRO"

    @Column(columnDefinition = "TEXT")
    private String detalheErro;

    @Column(name = "tempo_execucao_ms")
    private Long tempoExecucaoMs;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;
}
