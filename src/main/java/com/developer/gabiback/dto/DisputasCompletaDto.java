package com.developer.gabiback.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.developer.gabiback.entity.Disputas;
import com.developer.gabiback.entity.StatusDisputa;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DisputasCompletaDto {

    private Long id;
    @Enumerated(EnumType.STRING)
    private StatusDisputa status;
    private LocalDateTime dataCompra;
    private Long transacao;
    private Double valor;
    private String nomeVendedor;
    private String nickVendedor;
    private String emailVendedor;
    private String nomeComprador;
    private String nickComprador;
    private String emailComprador;
    private LocalDateTime dataPrimeiroComentario;
    private String nomePrimeiroComentario;
    private String nickPrimeiroComentario;
    private LocalDateTime dataUltimoComentario;
    private String nomeUltimoComentario;
    private String nickUltimoComentario;
    private String observacao;
    private String classificacao;
    private LocalDate acompanhamento;
    private String codigoRastreio;

    public DisputasCompletaDto(Disputas disputas){
        setId(disputas.getId());
        setDataCompra(disputas.getDataCompra());
        setTransacao(disputas.getTransacao());
        setValor(disputas.getValor());
        setNomeVendedor(disputas.getNomeVendedor());
        setNickVendedor(disputas.getNickVendedor());
        setEmailVendedor(disputas.getEmailVendedor());
        setNomeComprador(disputas.getNomeComprador());
        setNickComprador(disputas.getNickComprador());
        setEmailComprador(disputas.getEmailComprador());
        setDataPrimeiroComentario(disputas.getDataPrimeiroComentario());
        setNomePrimeiroComentario(disputas.getNomePrimeiroComentario()); //10
        setNickPrimeiroComentario(disputas.getNickPrimeiroComentario()); //11
        setDataUltimoComentario(disputas.getDataUltimoComentario());
        setNomeUltimoComentario(disputas.getNomeUltimoComentario());
        setNickUltimoComentario(disputas.getNickUltimoComentario());
        setObservacao(disputas.getObservacao());
        setClassificacao(disputas.getClassificacao());
        setAcompanhamento(disputas.getAcompanhamento());
        setStatus(disputas.getStatus());
        setCodigoRastreio(disputas.getCodigoRastreio());
    }
}
