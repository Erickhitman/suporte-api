package com.senai.suporte.suporte.service;


import com.senai.suporte.suporte.exception.RecursoNaoEncontradoException;
import com.senai.suporte.suporte.model.Solicitacao;
import com.senai.suporte.suporte.repository.SolicitacaoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.senai.suporte.suporte.model.Solicitacao.StatusSolicitacao;
import com.senai.suporte.suporte.model.Solicitacao.TipoProblema;
import java.util.List;

@Service
public class SolicitacaoService {
    private final SolicitacaoRepository repository;

    @Autowired
    public SolicitacaoService(SolicitacaoRepository repository) {
        this.repository = repository;
    }

    /* ======================================================================
        CREATE
       ======================================================================
    */

    @Transactional
    public SolicitacaoDto.Response criar (SolicitacaoDto.CriarRequest request) {
        Solicitacao solicitacao = new Solicitacao();
        solicitacao.setNif(request.getNif());
        solicitacao.setNomeSolicitante(request.getNomeSolicitante());
        solicitacao.setNumeroSala(request.getNumeroSala());
        solicitacao.setCodigoPatrimonio(request.getCodigoPatrimonio());
        solicitacao.setDescricaoProblema(request.getDescricaoProblema());
        solicitacao.setTipoProblema(request.getTipoProblema());
        solicitacao.setStatus(request.getStatus());
        return repository.save(solicitacao);
    }
    /*
        ======================================================================
         BUSCA
        ======================================================================
    */
    @Transactional(readOnly = true)
    public List<SolicitacaoDto.Response> listar(TipoProblema tipo, StatusSolicitacao status) {
        List<Solicitacao> lista;

        if (tipo != null && status != null) {
            lista = repository.findByStatusAndTipoProblema(status, tipo);
        } else if (tipo != null) {
            lista = repository.findByTipoProblema(tipo);
        } else if (status != null) {
            lista = repository.findByStatus(status);
        } else {
            lista = repository.findAll();
        }
        return lista.stream().map(this::toResponse).toList();
    }
    @Transactional(readOnly = true)
    public SolicitacaoDto.Response buscarporId(Long id) {
        Solicitacao solicitacao = repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada. ID" + id)));
        return toResponse(solicitacao);
    }


    /*
        ======================================================================
         UPDATE
        ======================================================================
    */
    @Transactional
    public Solicitacao atualizar(Long id, SolicitacaoDto.AtualizarRequest request) {
        Solicitacao existente = buscarporId(id);

        existente.setNif(request.getNif());
        existente.setNomeSolicitante(request.getNomeSolicitante());
        existente.setNumeroSala(request.getNumeroSala());
        existente.setCodigoPatrimonio(request.getCodigoPatrimonio());
        existente.setDescricaoProblema(request.getDescricaoProblema());
        existente.setTipoProblema(request.getTipoProblema());
        existente.setStatus(request.getStatus());

        return toResponse(repository.save(existente));
    }

    @Transactional
    public Solicitacao alterarStatus(Long id, StatusSolicitacao novoStatus) {
        Solicitacao solicitacao = buscarporId(id).orElseThrow(() -> new RecursoNaoEncontradoException("Solicitação não encontrada. ID: " + id));

        validarTransicaoDeStatus(solicitacao.getStatus(), novoStatus);
        solicitacao.setStatus(novoStatus);
        return toResponse(repository.save(solicitacao));
    }
    @Transactional
    public void excluir(Long id) {
        if(!repository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Solicitação não encontrada. ID: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public Solicitacao salvar(Solicitacao solicitacao) {
        return toResponse(repository.save(solicitacao));
    }

    private Solicitacao.Response toResponse(Solicitacao s) {
        Solicitacao.Response dto = new Solicitacao.Response();
        dto.setId(s.getId());
        dto.setNif(s.getNif());
        dto.setNomeSolicitante(s.getNomeSolicitante());
        dto.setNumeroSala(s.getNumeroSala());
        dto.setCodigoPatrimonio(s.getCodigoPatrimonio());
        dto.setDescricaoProblema(s.getDescricaoProblema());
        dto.setTipoProblema(s.getTipoProblema());
        dto.setStatus(s.getStatus());
        return dto;
    }

    private void validarTransicaoDeStatus(StatusSolicitacao atual, StatusSolicitacao novo) {
        boolean transicaoInvalida = (atual == StatusSolicitacao.PENDENTE && novo == StatusSolicitacao.RESOLVIDO) ||
                                    (atual == StatusSolicitacao.RESOLVIDO && novo == StatusSolicitacao.PENDENTE);
        if (transicaoInvalida) {
            throw new IllegalArgumentException("Transição de status inválida.");
        }
    }


}
