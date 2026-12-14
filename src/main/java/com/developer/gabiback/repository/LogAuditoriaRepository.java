package com.developer.gabiback.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.developer.gabiback.entity.LogAuditoriaEntity;

public interface LogAuditoriaRepository extends JpaRepository<LogAuditoriaEntity, Long> {
	
	@Modifying
    @Query("DELETE FROM LogAuditoriaEntity l WHERE l.dataHora < :dataLimite")
    int deletarLogsAnterioresA(@Param("dataLimite") LocalDateTime dataLimite);
}