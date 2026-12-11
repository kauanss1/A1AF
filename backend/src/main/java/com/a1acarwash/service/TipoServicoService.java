package com.a1acarwash.service;

import com.a1acarwash.domain.TipoServico;
import com.a1acarwash.dto.TipoServicoRequest;
import com.a1acarwash.dto.TipoServicoResponse;
import com.a1acarwash.repository.AgendamentoItemServicoRepository;
import com.a1acarwash.repository.ItemServicoRepository;
import com.a1acarwash.repository.TipoServicoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TipoServicoService {

    private final TipoServicoRepository repository;
    private final AgendamentoItemServicoRepository agendamentoItemRepository;
    private final ItemServicoRepository itemServicoRepository;

    public TipoServicoService(
            TipoServicoRepository repository,
            AgendamentoItemServicoRepository agendamentoItemRepository,
            ItemServicoRepository itemServicoRepository
    ) {
        this.repository = repository;
        this.agendamentoItemRepository = agendamentoItemRepository;
        this.itemServicoRepository = itemServicoRepository;
    }

    @Transactional
    public TipoServicoResponse cadastrar(TipoServicoRequest request) {
        TipoServico tipoServico = new TipoServico();
        tipoServico.setDescricao(request.descricao());
        tipoServico.setPrecoBase(request.precoBase());
        tipoServico.setDuracaoMin(request.duracaoMin());
        tipoServico.setCategoria(request.categoria());
        tipoServico.cadastrar();
        tipoServico = repository.save(tipoServico);
        return map(tipoServico);
    }

    @Transactional(readOnly = true)
    public List<TipoServicoResponse> listar() {
        return repository.findAll().stream().map(this::map).toList();
    }

    @Transactional(readOnly = true)
    public List<TipoServicoResponse> listarAtivos() {
        return repository.findByAtivoTrue().stream().map(this::map).toList();
    }

    @Transactional(readOnly = true)
    public TipoServicoResponse buscar(Long id) {
        return map(repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tipo de servico nao encontrado."
                )));
    }

    @Transactional
    public TipoServicoResponse editar(Long id, TipoServicoRequest request) {
        TipoServico tipoServico = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tipo de servico nao encontrado."
                ));
        tipoServico.setDescricao(request.descricao());
        tipoServico.setPrecoBase(request.precoBase());
        tipoServico.setDuracaoMin(request.duracaoMin());
        tipoServico.setCategoria(request.categoria());
        tipoServico.cadastrar();
        return map(repository.save(tipoServico));
    }

    @Transactional
    public TipoServicoResponse alterarAtivo(Long id, boolean ativo) {
        TipoServico tipoServico = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tipo de servico nao encontrado."
                ));
        tipoServico.setAtivo(ativo);
        return map(repository.save(tipoServico));
    }

    @Transactional
    public void remover(Long id) {
        TipoServico tipoServico = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tipo de servico nao encontrado."
                ));
        if (agendamentoItemRepository.existsByTipoServicoId(id)
                || itemServicoRepository.existsByTipoServicoId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este servico possui agendamentos ou ordens associados e nao pode ser removido. Desative-o para impedir novos usos."
            );
        }
        repository.delete(tipoServico);
    }

    private TipoServicoResponse map(TipoServico tipoServico) {
        return new TipoServicoResponse(
                tipoServico.getId(),
                tipoServico.getDescricao(),
                tipoServico.getPrecoBase(),
                tipoServico.getDuracaoMin(),
                tipoServico.getCategoria(),
                tipoServico.isAtivo()
        );
    }
}
