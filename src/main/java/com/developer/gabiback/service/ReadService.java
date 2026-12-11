package com.developer.gabiback.service;

import com.developer.gabiback.dto.DisputasCompletaDto;
import com.developer.gabiback.dto.DisputasDto;
import com.developer.gabiback.entity.Disputas;
import com.developer.gabiback.entity.Filtro;
import org.springframework.web.multipart.MultipartFile;

import java.awt.print.Pageable;
import java.util.List;

public interface ReadService {

    List<DisputasDto> readCsv(MultipartFile file);
    List<DisputasCompletaDto> getList();
    List<DisputasCompletaDto> getListFilter(Filtro filtro);
    List<DisputasCompletaDto> getList(String orderBy, String direction);
    void atualizarStatus(Long id, String novoStatus);
    DisputasCompletaDto salvaRegistro(Long id, DisputasDto disputasDto);
}

