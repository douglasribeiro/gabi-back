package com.developer.gabiback.service;

import com.developer.gabiback.dto.DisputasCompletaDto;
import com.developer.gabiback.dto.DisputasDto;
import com.developer.gabiback.entity.Disputas;
import com.developer.gabiback.entity.Filtro;
import com.developer.gabiback.entity.StatusDisputa;
import com.developer.gabiback.repository.DisputasRepository;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReadServiceImpl implements ReadService {

    private static final Logger log = LoggerFactory.getLogger(ReadServiceImpl.class);
    private final DisputasRepository repository;

//    public List<DisputasDto> readCsv(MultipartFile file){
//        if (file.isEmpty()) {
//            throw new IllegalArgumentException();
//        }
//
//        try (Reader reader = new BufferedReader(
//                new InputStreamReader(file.getInputStream(), StandardCharsets.ISO_8859_1))) {
//
//
//            CsvToBean<DisputasDto> csvToBean = new CsvToBeanBuilder<DisputasDto>(reader)
//                    .withType(DisputasDto.class)
//                    .withSeparator(';')
//                    .withSkipLines(1)
//                    .withIgnoreLeadingWhiteSpace(true)
//                    .build();
//
//            List<DisputasDto> disputas = csvToBean.parse();
//
//            disputas.forEach(dto -> {
//                if (dto == null || dto.getTransacao() == null) {
//                    log.info("Pulando linha inválida ou com transação em branco. Pulando linha inválida ou com transação em branco.");
//                    return;
//                }
//
//                if (repository.findByTransacao(dto.getTransacao()).isEmpty()){
//                    Disputas novaDisputa = new Disputas(dto);
//                    novaDisputa.setStatus(StatusDisputa.ABERTO);
//
//                    repository.save(novaDisputa);
//                    log.info("Transação " + dto.getTransacao() + " salva com sucesso.");
//                } else {
//                    log.info("Transação " + dto.getTransacao() + " já existe no banco. Pulando...");
//                }
//            });
//
//            return disputas;
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            log.error("Erro ao processar o CSV: " + e.getMessage(), e);
//            throw new IllegalArgumentException("Erro ao processar o CSV: " + e.getMessage(), e);
//        }
//    }

    public List<DisputasDto> readCsv(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("O arquivo CSV está vazio.");
        }

        try {
            byte[] bytes = file.getBytes();
            Charset charset = detectarCharset(bytes);

            try (Reader reader = new BufferedReader(
                    new InputStreamReader(new ByteArrayInputStream(bytes), charset))) {

                CsvToBean<DisputasDto> csvToBean = new CsvToBeanBuilder<DisputasDto>(reader)
                        .withType(DisputasDto.class)
                        .withSeparator(';')
                        .withSkipLines(1)
                        .withIgnoreLeadingWhiteSpace(true)
                        .build();

                List<DisputasDto> disputas = csvToBean.parse();

                disputas.forEach(dto -> {
                    if (dto == null || dto.getTransacao() == null) {
                        log.info("Pulando linha inválida ou com transação em branco.");
                        return;
                    }

                    if (repository.findByTransacao(dto.getTransacao()).isEmpty()) {
                        Disputas novaDisputa = new Disputas(dto);
                        novaDisputa.setStatus(StatusDisputa.ABERTO);

                        repository.save(novaDisputa);
                        log.info("Transação {} salva com sucesso.", dto.getTransacao());
                    } else {
                        log.info("Transação {} já existe no banco. Pulando...", dto.getTransacao());
                    }
                });

                return disputas;
            }
        } catch (Exception e) {
            log.error("Erro ao processar o CSV: {}", e.getMessage(), e);
            throw new IllegalArgumentException("Erro ao processar o CSV: " + e.getMessage(), e);
        }
    }

    private Charset detectarCharset(byte[] bytes) {
        try {
            StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes));
            return StandardCharsets.UTF_8;
        } catch (CharacterCodingException e) {
            return Charset.forName("Windows-1252");
        }
    }



    @Override
    public List<DisputasCompletaDto> getList() {
        List<DisputasCompletaDto> disputas = repository.findAll().stream()
                .map(DisputasCompletaDto::new)
                .toList();
        return disputas;
    }

    @Override
    public List<DisputasCompletaDto> getListFilter(Filtro filtro) {
        if(filtro.getDataPrimeiroComentario() != null){
            filtro.setDataPrimeiroComentarioIni(filtro.getDataPrimeiroComentario().toLocalDate().atStartOfDay());
            filtro.setDataPrimeiroComentarioFim(filtro.getDataPrimeiroComentario().toLocalDate().atTime(23, 59, 59));
        }

        if(filtro.getDataCompra() != null){
            filtro.setDataCompraIni(filtro.getDataCompra().toLocalDate().atStartOfDay());
            filtro.setDataCompraFim(filtro.getDataCompra().toLocalDate().atTime(23, 59, 59));
        }

        if(filtro.getDataUltimoComentario() != null){
            filtro.setDataUltimoComentarioIni(filtro.getDataUltimoComentario().toLocalDate().atStartOfDay());
            filtro.setDataUltimoComentarioFim(filtro.getDataUltimoComentario().toLocalDate().atTime(23, 59, 59));
        }

        if(filtro.getAcompanhamento() != null){
            filtro.setAcompanhamentoIni(filtro.getAcompanhamento().toLocalDate().atStartOfDay());
            filtro.setAcompanhamentoFim(filtro.getAcompanhamento().toLocalDate().atTime(23,59,59));
        }

        List<Disputas> listaDisputas = repository.findByFilter(filtro);
        List<DisputasCompletaDto> list = listaDisputas.stream()
                .map(disputa -> new DisputasCompletaDto(disputa)).toList();
        return list;
    }
}
/*
@Override
public List<DisputasCompletaDto> getListFilter(Filtro filtro) {
    LocalDate dataDoFiltro = filtro.getDtPrimComent();
    // 1. Converte para LocalDateTime
    LocalDateTime dataConvertidaParaDateTime = dataDoFiltro != null ? dataDoFiltro.atStartOfDay() : null;

    // 2. Passa a data convertida explicitamente para o repositório (ajuste a assinatura no seu Repository se necessário)
    List<DisputasCompletaDto> list = repository.findByFilter(dataConvertidaParaDateTime).stream()
            .map(disputa -> new DisputasCompletaDto(disputa)).toList();
    return list;
}

 */