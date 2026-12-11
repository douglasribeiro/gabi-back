package com.developer.gabiback.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import com.developer.gabiback.dto.DisputasDto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE disputas SET ativo = false WHERE id = ?")
@Where(clause = "ativo = true")
@Table(name = "disputas")
public class Disputas extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //@Convert(converter = StatusDisputaConverter.class) // Opcional se usar autoApply=true
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private StatusDisputa status;
    private LocalDateTime dataCompra; // "Data Compra";
    private Long transacao; //Transação;
    private Double valor; //Valor;
    private String nomeVendedor; //"Nome Vendedor";
    private String nickVendedor; //"Nick Vendedor";
    private String emailVendedor; //"E-Mail Vendedor";
    private String nomeComprador; //"Nome Comprador";
    private String nickComprador; //"Nick Comprador";
    private String emailComprador; //"E-Mail Comprador";
    private LocalDateTime dataPrimeiroComentario; //"Data Primeiro Coment";
    private String nomePrimeiroComentario; //"Nome Primeiro Coment";
    private String nickPrimeiroComentario; // "Nick Primeiro Coment";
    private LocalDateTime dataUltimoComentario; //"Data Ult Coment";
    private String nomeUltimoComentario; //"Nome Ult Coment";
    private String nickUltimoComentario; //"Nick Ult Coment"
    private String codigoRastreio; //Código de Rastreio
    @Size(max = 2000, message = "O campo deve ter no máximo 2000 caracteres")
    @Column(length = 2000)
    private String observacao;
    private String classificacao;
    private LocalDate acompanhamento;

    public Disputas(DisputasDto disputasDto){
        setDataCompra(disputasDto.getDataCompra()); //0
        setTransacao(disputasDto.getTransacao()); //1
        setValor(disputasDto.getValor()); //2
        setNomeVendedor(disputasDto.getNomeVendedor()); //3
        setNickVendedor(disputasDto.getNickVendedor()); //4
        setEmailVendedor(disputasDto.getEmailVendedor()); //5
        setNomeComprador(disputasDto.getNomeComprador()); //6
        setNickComprador(disputasDto.getNickComprador()); //7
        setEmailComprador(disputasDto.getEmailComprador()); //8
        setDataPrimeiroComentario(disputasDto.getDataPrimeiroComentario()); //9
        setNomePrimeiroComentario(disputasDto.getNomePrimeiroComentario()); //10
        setNickPrimeiroComentario(disputasDto.getNickPrimeiroComentario()); //11
        setDataUltimoComentario(disputasDto.getDataUltimoComentario()); //12
        setNomeUltimoComentario(disputasDto.getNomeUltimoComentario()); //13
        setNickUltimoComentario(disputasDto.getNickUltimoComentario()); //14
        setStatus(disputasDto.getStatus());
        setObservacao(disputasDto.getObservacao());
        setClassificacao(disputasDto.getClassificacao());
        setAcompanhamento(disputasDto.getAcompanhamento());
        setCodigoRastreio(disputasDto.getCodigoRastreio());;
    }
}
