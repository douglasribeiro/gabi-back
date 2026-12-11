package com.developer.gabiback.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.developer.gabiback.entity.BaseEntity;
import com.developer.gabiback.entity.Disputas;
import com.developer.gabiback.entity.StatusDisputa;
import com.developer.gabiback.util.MoneyConverter;
import com.opencsv.bean.CsvBindByPosition;
import com.opencsv.bean.CsvCustomBindByPosition;
import com.opencsv.bean.CsvDate;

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
public class DisputasDto extends BaseEntity {

    private Long id;

    @CsvBindByPosition(position = 0)
    @CsvDate("dd/MM/yyyy HH:mm")
    private LocalDateTime dataCompra;

    @CsvBindByPosition(position = 1)
    private Long transacao;

    //@CsvCustomBindByName(column = "Valor", converter = MoneyConverter.class)
    @CsvCustomBindByPosition(position = 2, converter = MoneyConverter.class)
    private Double valor;

    @CsvBindByPosition(position = 3)
    private String nomeVendedor;

    @CsvBindByPosition(position = 4)
    private String nickVendedor;

    @CsvBindByPosition(position = 5)
    private String emailVendedor;

    @CsvBindByPosition(position = 6)
    private String nomeComprador;

    @CsvBindByPosition(position = 7)
    private String nickComprador;

    @CsvBindByPosition(position = 8)
    private String emailComprador;

    @CsvBindByPosition(position = 9)
    @CsvDate("dd/MM/yyyy HH:mm")
    private LocalDateTime dataPrimeiroComentario;

    @CsvBindByPosition(position = 10)
    private String nomePrimeiroComentario;

    @CsvBindByPosition(position = 11)
    private String nickPrimeiroComentario;

    @CsvBindByPosition(position = 12)
    @CsvDate("dd/MM/yyyy HH:mm")
    private LocalDateTime dataUltimoComentario;

    @CsvBindByPosition(position = 13)
    private String nomeUltimoComentario;

    @CsvBindByPosition(position = 14)
    private String nickUltimoComentario;

    @CsvBindByPosition(position = 15)
    private String codigoRastreio;

    @Enumerated(EnumType.STRING)
    private StatusDisputa status;

    private String observacao;

    private String classificacao;

    private LocalDate acompanhamento;

    public DisputasDto(Disputas disputas){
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
        setNomePrimeiroComentario(disputas.getNomePrimeiroComentario());
        setNickPrimeiroComentario(disputas.getNickPrimeiroComentario());
        setDataUltimoComentario(disputas.getDataUltimoComentario());
        setNomeUltimoComentario(disputas.getNomeUltimoComentario());
        setNickUltimoComentario(disputas.getNickUltimoComentario());
        setObservacao(disputas.getObservacao());
        setClassificacao(disputas.getClassificacao());
        setAcompanhamento(disputas.getAcompanhamento());
        setCodigoRastreio(disputas.getCodigoRastreio());
    }
}
// Data Compra	Transação	Valor	Nome Vendedor	Nick Vendedor	E-Mail Vendedor	Nome Comprador	Nick Comprador	E-Mail Comprador	Data Primeiro Coment	Nome Primeiro Coment	Nick Primeiro Coment	Data Ult Coment	Nome Ult Coment	Nick Ult Coment	Código de Rastreio