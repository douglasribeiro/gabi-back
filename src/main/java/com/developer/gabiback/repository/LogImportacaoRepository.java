package com.developer.gabiback.repository;

import com.developer.gabiback.entity.Disputas;
import com.developer.gabiback.entity.Filtro;
import com.developer.gabiback.entity.LogImportacao;
import com.developer.gabiback.entity.StatusDisputa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LogImportacaoRepository extends JpaRepository<LogImportacao, Long> {

}
