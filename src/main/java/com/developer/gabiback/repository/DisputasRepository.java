package com.developer.gabiback.repository;

import com.developer.gabiback.entity.Disputas;
import com.developer.gabiback.entity.Filtro;
import com.developer.gabiback.entity.StatusDisputa;
import com.opencsv.bean.CsvToBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

//public interface DisputasRepository extends JpaRepository<Disputas, Long> {
public interface DisputasRepository extends JpaRepository<Disputas, Long>, JpaSpecificationExecutor<Disputas> {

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

//    @Query(value = "select d from Disputas d" +
//            " where 1 = 1 " +
//            " and (:#{#filtro.status} is null or d.status = :#{#filtro.status})" +
//            " and (:#{#filtro.dataCompra} is null or d.dataCompra between :#{#filtro.dataCompraIni} and :#{#filtro.dataCompraFim})"+
//            " and (:#{#filtro.transacao} is null or d.transacao = :#{#filtro.transacao})" +
//            " and (:#{#filtro.valor} is null or d.valor = :#{#filtro.valor})" +
//            //" and (:#{#filtro.nomeVendedor} is null or d.nomeVendedor = :#{#filtro.nomeVendedor})" +
//            " AND (:#{#filtro.nomeVendedor} IS NULL OR :#{#filtro.nomeVendedor} = '' OR LOWER(d.nomeVendedor) LIKE LOWER(CONCAT('%', :#{#filtro.nomeVendedor}, '%')))" +
//            " and (:#{#filtro.nickVendedor} is null or :#{#filtro.nickVendedor} = '' or LOWER(d.nickVendedor) LIKE LOWER(CONCAT('%', :#{#filtro.nickVendedor}, '%')))" +
//            " and (:#{#filtro.emailVendedor} is null or :#{#filtro.emailVendedor} = '' or LOWER(d.emailVendedor) LIKE LOWER(CONCAT('%', :#{#filtro.emailVendedor}, '%')))" +
//            " and (:#{#filtro.nomeComprador} is null or d.nomeComprador = :#{#filtro.nomeComprador})" +
//            " and (:#{#filtro.nickComprador} is null or d.nickComprador = :#{#filtro.nickComprador})" +
//            " and (:#{#filtro.emailComprador} is null or d.emailComprador = :#{#filtro.emailComprador})" +
//            " and (:#{#filtro.dataPrimeiroComentario} is null or d.dataPrimeiroComentario between :#{#filtro.dataPrimeiroComentarioIni} and :#{#filtro.dataPrimeiroComentarioFim})"+
//            " and (:#{#filtro.nomePrimeiroComentario} is null or d.nomePrimeiroComentario = :#{#filtro.nomePrimeiroComentario})" +
//            " and (:#{#filtro.nickPrimeiroComentario} is null or d.nickPrimeiroComentario = :#{#filtro.nickPrimeiroComentario})" +
//            " and (:#{#filtro.dataUltimoComentario}  is null or d.dataUltimoComentario  between :#{#filtro.dataUltimoComentarioIni} and :#{#filtro.dataUltimoComentarioFim})"+
//            " and (:#{#filtro.nomeUltimoComentario} is null or d.nomeUltimoComentario = :#{#filtro.nomeUltimoComentario})" +
//            " and (:#{#filtro.nickUltimoComentario} is null or d.nickUltimoComentario = :#{#filtro.nickUltimoComentario})" +
//            " and (:#{#filtro.observacao} is null or d.observacao = :#{#filtro.observacao})" +
//            " and (:#{#filtro.classificacao} is null or d.classificacao = :#{#filtro.classificacao})" +
//            " and (:#{#filtro.acompanhamento} is null or d.acompanhamento between :#{#filtro.acompanhamentoIni} and :#{#filtro.acompanhamentoFim})"
//    )

    @Query(value = "select d from Disputas d" +
            " where 1 = 1 "+
            " and (CAST(:#{#filtro.status} as string) is null or :#{#filtro.status} = '' or :#{#filtro.status} = 'TODOS' or CAST(d.status as string) = :#{#filtro.status})"+
            " and (CAST(:#{#filtro.dataCompraIni} as timestamp) is null or d.dataCompra between :#{#filtro.dataCompraIni} and :#{#filtro.dataCompraFim})"+
            " and (CAST(:#{#filtro.transacao} as string) is null or d.transacao = :#{#filtro.transacao})"+
            " and (CAST(:#{#filtro.valor} as double) is null or d.valor = :#{#filtro.valor})"+
//            " and (CAST(:#{#filtro.nomeVendedor} as string) is null or :#{#filtro.nomeVendedor} = '' or LOWER(d.nomeVendedor) LIKE LOWER(CONCAT('%', :#{#filtro.nomeVendedor}, '%')))"+
//            " and (CAST(:#{#filtro.nickVendedor} as string) is null or :#{#filtro.nickVendedor} = '' or LOWER(d.nickVendedor) LIKE LOWER(CONCAT('%', :#{#filtro.nickVendedor}, '%')))"+
//            " and (CAST(:#{#filtro.emailVendedor} as string) is null or :#{#filtro.emailVendedor} = '' or LOWER(d.emailVendedor) LIKE LOWER(CONCAT('%', :#{#filtro.emailVendedor}, '%')))"+
//            " and (CAST(:#{#filtro.nomeComprador} as string) is null or d.nomeComprador = :#{#filtro.nomeComprador})" +
//            " and (CAST(:#{#filtro.nickComprador} as string) is null or d.nickComprador = :#{#filtro.nickComprador})" +
//            " and (CAST(:#{#filtro.emailComprador} as string) is null or d.emailComprador = :#{#filtro.emailComprador})"+
            " and (CAST(:#{#filtro.dataPrimeiroComentarioIni} as timestamp) is null or d.dataPrimeiroComentario between :#{#filtro.dataPrimeiroComentarioIni} and :#{#filtro.dataPrimeiroComentarioFim})"
//            " and (CAST(:#{#filtro.nomePrimeiroComentario} as string) is null or d.nomePrimeiroComentario = :#{#filtro.nomePrimeiroComentario})" +
//            " and (CAST(:#{#filtro.nickPrimeiroComentario} as string) is null or d.nickPrimeiroComentario = :#{#filtro.nickPrimeiroComentario})" +
//            " and (CAST(:#{#filtro.dataUltimoComentarioIni} as timestamp) is null or d.dataUltimoComentario between :#{#filtro.dataUltimoComentarioIni} and :#{#filtro.dataUltimoComentarioFim})"+
//            " and (CAST(:#{#filtro.nomeUltimoComentario} as string) is null or d.nomeUltimoComentario = :#{#filtro.nomeUltimoComentario})" +
//            " and (CAST(:#{#filtro.nickUltimoComentario} as string) is null or d.nickUltimoComentario = :#{#filtro.nickUltimoComentario})" +
//            " and (CAST(:#{#filtro.observacao} as string) is null or d.observacao = :#{#filtro.observacao})" +
//            " and (CAST(:#{#filtro.classificacao} as string) is null or d.classificacao = :#{#filtro.classificacao})" +
//            " and (CAST(:#{#filtro.acompanhamentoIni} as timestamp) is null or d.acompanhamento between :#{#filtro.acompanhamentoIni} and :#{#filtro.acompanhamentoFim})"
    )
    List<Disputas> findByFilter(@Param("filtro") Filtro filtro);

}
