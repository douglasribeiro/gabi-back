package com.developer.gabiback.service;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.developer.gabiback.dto.DisputasCompletaDto;
import com.developer.gabiback.dto.DisputasDto;
import com.developer.gabiback.entity.Disputas;
import com.developer.gabiback.entity.Filtro;
import com.developer.gabiback.entity.LogImportacao;
import com.developer.gabiback.entity.StatusDisputa;
import com.developer.gabiback.repository.DisputasRepository;
import com.developer.gabiback.repository.LogImportacaoRepository;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class ReadServiceImpl implements ReadService {

    private static final Logger log = LoggerFactory.getLogger(ReadServiceImpl.class);
    private final DisputasRepository repository;
    private final LogImportacaoRepository logImportacaoRepository;

    public List<DisputasDto> readCsv(MultipartFile file) {
        AtomicLong contador = new AtomicLong(0);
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
                Long registrosBanco = repository.count();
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
                        contador.incrementAndGet();
                    } else {
                        log.info("Transação {} já existe no banco. Pulando...", dto.getTransacao());
                    }
                });
                Long novosRegistros = contador.get();
                LogImportacao  logImportacao = new LogImportacao();
                logImportacao.setRegAntes(registrosBanco);
                logImportacao.setRegApos(registrosBanco + novosRegistros);
                logImportacaoRepository.save(logImportacao);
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
        if(filtro.getDtPrimComent() != null){
            filtro.setDataPrimeiroComentarioIni(filtro.getDtPrimComent().toLocalDate().atStartOfDay());
            filtro.setDataPrimeiroComentarioFim(filtro.getDtPrimComent().toLocalDate().atTime(23, 59, 59));
        }

        if(filtro.getDataCompra() != null){
            filtro.setDataCompraIni(filtro.getDataCompra().toLocalDate().atStartOfDay());
            filtro.setDataCompraFim(filtro.getDataCompra().toLocalDate().atTime(23, 59, 59));
        }

        if(filtro.getDtUltComent() != null){
            filtro.setDataUltimoComentarioIni(filtro.getDtUltComent().toLocalDate().atStartOfDay());
            filtro.setDataUltimoComentarioFim(filtro.getDtUltComent().toLocalDate().atTime(23, 59, 59));
        }

        if(filtro.getAcompanhamento() != null){
            filtro.setAcompanhamentoIni(filtro.getAcompanhamento().toLocalDate().atStartOfDay());
            filtro.setAcompanhamentoFim(filtro.getAcompanhamento().toLocalDate().atTime(23,59,59));
        }

        List<Disputas> listaDisputas = repository.findAll(DisputasSpecs.comFiltro(filtro));
        List<DisputasCompletaDto> list = listaDisputas.stream()
                .map(disputa -> new DisputasCompletaDto(disputa)).toList();
        return list;
    }

    @Override
    public List<DisputasCompletaDto> getList(String orderBy, String direction) {
        // Define um padrão caso nenhum filtro de ordenação seja informado
        String campo = (orderBy != null && !orderBy.isBlank()) ? orderBy : "id";
        Sort.Direction dir = (direction != null && direction.equalsIgnoreCase("DESC"))
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        return repository.findAll(Sort.by(dir, campo)).stream()
                .map(DisputasCompletaDto::new)
                .toList();
    }
    
    @Override
    @Transactional
    public void atualizarStatus(Long id, String novoStatus) {
        var entidade = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Registro não encontrado: " + id));
        
        // Se status na entidade for String:
        //entidade.setStatus(novoStatus);
        
        // Caso status na entidade seja um Enum (ex: StatusEnum.ABERTO / StatusEnum.FECHADO):
         entidade.setStatus(StatusDisputa.valueOf(novoStatus));
        
        repository.save(entidade);
    }

	@Override
	public DisputasCompletaDto salvaRegistro(Long id, DisputasDto disputasDto) {
		Disputas disputas = repository.findById(id).orElseThrow();
		disputas.setAcompanhamento(disputasDto.getAcompanhamento());
		disputas.setClassificacao(disputasDto.getClassificacao());
		disputas.setObservacao(disputasDto.getObservacao());
		return new DisputasCompletaDto(repository.save(disputas));
	}

}
