package com.developer.gabiback.service;

import org.springframework.data.jpa.domain.Specification;

import com.developer.gabiback.entity.Disputas;
import com.developer.gabiback.entity.Filtro;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class DisputasSpecs {

	public static Specification<Disputas> comFiltro(Filtro filtro) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filtro.getStatus() != null && !filtro.getStatus().isBlank() 
                    && !"TODOS".equalsIgnoreCase(filtro.getStatus())) {
                predicates.add(cb.equal(root.get("status"), filtro.getStatus()));
            }

            // Datas (trata início e fim de forma segura)
            addBetween(predicates, cb, root.get("dataCompra"), filtro.getDataCompraIni(), filtro.getDataCompraFim());
            addBetween(predicates, cb, root.get("dataPrimeiroComentario"), filtro.getDataPrimeiroComentarioIni(), filtro.getDataPrimeiroComentarioFim());
            addBetween(predicates, cb, root.get("dataUltimoComentario"), filtro.getDataUltimoComentarioIni(), filtro.getDataUltimoComentarioFim());
            addBetween(predicates, cb, root.get("acompanhamento"), filtro.getAcompanhamentoIni(), filtro.getAcompanhamentoFim());

            // Numéricos
            if (filtro.getTransacao() != null) {
                predicates.add(cb.equal(root.get("transacao"), filtro.getTransacao()));
            }
            if (filtro.getValor() != null && Double.compare(filtro.getValor(), 0.0) != 0) {
                predicates.add(cb.equal(root.get("valor"), filtro.getValor()));
            }

            // Textos com LIKE (Case Insensitive)
            addLike(predicates, cb, root.get("nomeVendedor"), filtro.getNomeVendedor());
            addLike(predicates, cb, root.get("nickVendedor"), filtro.getNickVendedor());
            addLike(predicates, cb, root.get("emailVendedor"), filtro.getEmailVendedor());

            // Textos com igualdade exata
            addEqual(predicates, cb, root.get("nomeComprador"), filtro.getNomeComprador());
            addEqual(predicates, cb, root.get("nickComprador"), filtro.getNickComprador());
            addEqual(predicates, cb, root.get("emailComprador"), filtro.getEmailComprador());
            addEqual(predicates, cb, root.get("nomePrimeiroComentario"), filtro.getNomePrimeiroComentario());
            addEqual(predicates, cb, root.get("nickPrimeiroComentario"), filtro.getNickPrimeiroComentario());
            addEqual(predicates, cb, root.get("nomeUltimoComentario"), filtro.getNomeUltimoComentario());
            addEqual(predicates, cb, root.get("nickUltimoComentario"), filtro.getNickUltimoComentario());
            addEqual(predicates, cb, root.get("observacao"), filtro.getObservacao());
            addEqual(predicates, cb, root.get("classificacao"), filtro.getClassificacao());

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static void addLike(List<Predicate> predicates, jakarta.persistence.criteria.CriteriaBuilder cb, 
                                jakarta.persistence.criteria.Path<String> path, String value) {
        if (value != null && !value.isBlank()) {
            predicates.add(cb.like(cb.lower(path), "%" + value.toLowerCase() + "%"));
        }
    }

    private static void addEqual(List<Predicate> predicates, jakarta.persistence.criteria.CriteriaBuilder cb, 
                                 jakarta.persistence.criteria.Path<String> path, String value) {
        if (value != null && !value.isBlank()) {
            predicates.add(cb.equal(path, value));
        }
    }

    private static <Y extends Comparable<? super Y>> void addBetween(List<Predicate> predicates, 
            jakarta.persistence.criteria.CriteriaBuilder cb, jakarta.persistence.criteria.Path<Y> path, Y ini, Y fim) {
        if (ini != null && fim != null) {
            predicates.add(cb.between(path, ini, fim));
        } else if (ini != null) {
            predicates.add(cb.greaterThanOrEqualTo(path, ini));
        } else if (fim != null) {
            predicates.add(cb.lessThanOrEqualTo(path, fim));
        }
    }
}