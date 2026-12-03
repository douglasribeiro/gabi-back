package com.developer.gabiback.repository;

import com.developer.gabiback.entity.Disputas;
import com.developer.gabiback.entity.Filtro;
import com.developer.gabiback.entity.StatusDisputa;
import com.opencsv.bean.CsvToBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface DisputasRepository extends JpaRepository<Disputas, Long> {

    Optional<Disputas> findByTransacao(Long transacao);

    @Query("select d from Disputas d" +
            " where 1 = 1 " +
            " and (:status is null or d.status = :status)" +
            " and (:dataCompra is null or d.dataCompra = :dataCompra)" +
            " and (:transacao is null or d.transacao = :transacao)" +
            " and (:valor is null or d.valor = :valor)" +
            " and (:nomeVendedor is null or d.nomeVendedor = :nomeVendedor)" +
            " and (:nickVendedor is null or d.nickVendedor = :nickVendedor)" +
            " and (:emailVendedor is null or d.emailVendedor = :emailVendedor)" +
            " and (:nomeComprador is null or d.nomeComprador = :nomeComprador)" +
            " and (:nickComprador is null or d.nickComprador = :nickComprador)" +
            " and (:emailComprador is null or d.emailComprador = :emailComprador)" +
            " and (:datatPrimeiroComentario is null or d.dataPrimeiroComentario = :dataPrimeiroComentario)" +
            " and (:nomePrimeiroComentario is null or d.nomePrimeiroComentario = :nomeUltimoComentario)" +
            " and (:nickPrimeiroComentario is null or d.nickPrimeiroComentario = :nickPrimeiroComentario)" +
            " and (:dataUltimoComentario is null or d.dataUltimoComentario = :dataUltimoComentario)" +
            " and (:nomeUltimoComentario is null or d.nomeUltimoComentario = :nomeUltimoComentario)" +
            " and (:nickUltimoComentario is null or d.nickUltimoComentario = :nickUltimoComentario)" +
            " and (:observacao is null or d.observacao = :observacao)" +
            " and (:classificacao is null or d.classificacao = :classificacao)" +
            " and (:acompanhamento is null or d.acompanhamento = :acompanhamento)")
    List<Disputas> findByFilter(
            @Param("status") StatusDisputa status,
            @Param("dataCompra") LocalDateTime dataCompra,
            @Param("transacao") Long transacao,
            @Param("valor") Double valor,
            @Param("nomeVendedor") String nomeVendedor,
            @Param("nickVendedor") String nickVendedor,
            @Param("emailVendedor") String emailVendedor,
            @Param("nomeComprador") String nomeComprador,
            @Param("nickComprador") String nickComprador,
            @Param("emailComprador") String emailComprador,
            @Param("dataPrimeiroComentario") LocalDate dataPrimeiroComentario,
            @Param("nomePrimeiroComentario") String nomePrimeiroComentario,
            @Param("nickPrimeiroComentario") String nickPrimeiroComentario,
            @Param("dataUltimoComentario") LocalDate dataUltimoComentario, // Adicionado (faltava nos parâmetros do método)
            @Param("nomeUltimoComentario") String nomeUltimoComentario,
            @Param("nickUltimoComentario") String nickUltimoComentario,
            @Param("observacao") String observacao,
            @Param("classificacao") String classificacao,
            @Param("acompanhamento") String acompanhamento
    );

    @Query(value = "select d from Disputas d" +
            " where 1 = 1 " +
            " and (:#{#filtro.status} is null or d.status = :#{#filtro.status})" +
            " and (:#{#filtro.dataCompra} is null or d.dataCompra between :#{#filtro.dataCompraIni} and :#{#filtro.dataCompraFim})"+
            " and (:#{#filtro.transacao} is null or d.transacao = :#{#filtro.transacao})" +
            " and (:#{#filtro.valor} is null or d.valor = :#{#filtro.valor})" +
            " and (:#{#filtro.nomeVendedor} is null or d.nomeVendedor = :#{#filtro.nomeVendedor})" +
            " and (:#{#filtro.nickVendedor} is null or d.nickVendedor = :#{#filtro.nickVendedor})" +
            " and (:#{#filtro.emailVendedor} is null or d.emailVendedor = :#{#filtro.emailVendedor})" +
            " and (:#{#filtro.nomeComprador} is null or d.nomeComprador = :#{#filtro.nomeComprador})" +
            " and (:#{#filtro.nickComprador} is null or d.nickComprador = :#{#filtro.nickComprador})" +
            " and (:#{#filtro.emailComprador} is null or d.emailComprador = :#{#filtro.emailComprador})" +
            " and (:#{#filtro.dataPrimeiroComentario} is null or d.dataPrimeiroComentario between :#{#filtro.dataPrimeiroComentarioIni} and :#{#filtro.dataPrimeiroComentarioFim})"+
            " and (:#{#filtro.nomePrimeiroComentario} is null or d.nomePrimeiroComentario = :#{#filtro.nomePrimeiroComentario})" +
            " and (:#{#filtro.nickPrimeiroComentario} is null or d.nickPrimeiroComentario = :#{#filtro.nickPrimeiroComentario})" +
            " and (:#{#filtro.dataUltimoComentario}  is null or d.dataUltimoComentario  between :#{#filtro.dataUltimoComentarioIni} and :#{#filtro.dataUltimoComentarioFim})"+
            " and (:#{#filtro.nomeUltimoComentario} is null or d.nomeUltimoComentario = :#{#filtro.nomeUltimoComentario})" +
            " and (:#{#filtro.nickUltimoComentario} is null or d.nickUltimoComentario = :#{#filtro.nickUltimoComentario})" +
            " and (:#{#filtro.observacao} is null or d.observacao = :#{#filtro.observacao})" +
            " and (:#{#filtro.classificacao} is null or d.classificacao = :#{#filtro.classificacao})" +
            " and (:#{#filtro.acompanhamento} is null or d.acompanhamento between :#{#filtro.acompanhamentoIni} and :#{#filtro.acompanhamentoFim})"
    )
    List<Disputas> findByFilter(@Param("filtro") Filtro filtro);

    CsvToBean<Object> findAll(Sort.Direction direction, String dataCompra);
// " and (:#{#filtro.dtPrimComentInicio} is null or :#{#filtro.dtPrimComentFim} is null or d.dtPrimComent between :#{#filtro.dtPrimComentInicio} and :#{#filtro.dtPrimComentFim})"
}
