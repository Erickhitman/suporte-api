package com.senai.suporte.suporte.controller;

import com.senai.suporte.suporte.model.Solicitacao;
import com.senai.suporte.suporte.repository.SolicitacaoRepository;
import com.senai.suporte.suporte.service.SolicitacaoService;
import jakarta.validation.Valid;
import org.hibernate.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RestController
@RequestMapping("/api/solicitacao")
@Tag(name = "Solicitacao", description = "CRUD para gerenciamento de solicitações de suporte técnico")
public class SolicitacaoController {

    private final SolicitacaoService service;

    // Injeção via construtor — melhor prática (mais fácil de testar)
    @Autowired
    public SolicitacaoController(SolicitacaoService service) {
        this.service = service;
    }

    // =========================================================
    //  GET /api/solicitacoes
    // Listar todas (com filtro opcionais via query params)
    // =========================================================

    @GetMapping
    @Operation(summary = "Listar todas as solicitações", description = "Retorna uma lista com todas as solicitações de suporte técnico")
    public ResponseEntity<List<SolicitacaoDto.Response>> listar(
            @Parameter(description = "Filtro por tipo de problema")
            @RequestParam(required = false) Solicitacao.TipoProblema tipo,

            @Parameter(description = "Filtro por status")
            @RequestParam(required = false) Solicitacao.Status status
    ) {
        List<SolicitacaoDto> solicitacoes = service.listarSolicitacoes();
        return ResponseEntity.ok(solicitacoes);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar por ID")
    @ApiResponse(responseCode = "200", description = "Solicitação encontrada")
    @ApiResponse(responseCode = "404", description = "Solicitação não encontrada")
    public ResponseEntity<SolicitacaoDto.Response> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(solicitacao);
    }

    @PostMapping
    @Operation(summary = "Criar nova solicitação")
    @ApiResponse(responseCode = "201", description = "Solicitação criada com sucesso"),
    @ApiResponse(responseCode = "400", description = "Dados inválidos"){

    }
    // =========================================================
    //  SALVAR NOVA SOLICITAÇÃO
    // =========================================================

    /**
     * POST /solicitacao → recebe os dados do formulário e salva
     *
     * @Valid         → dispara as validações da entidade (@NotBlank, etc.)
     * BindingResult → captura os erros — DEVE vir logo após o @Valid
     */
    @PostMapping
    public String salvar(
            @Valid @ModelAttribute Solicitacao solicitacao,
            BindingResult resultado,
            Model model,
            RedirectAttributes flash) {

        // Se houver erros de validação, volta pro formulário mostrando os erros
        if (resultado.hasErrors()) {
            model.addAttribute("tipos", Solicitacao.TipoProblema.values());
            return "solicitacao/formulario";
        }

        solicitacaoService.salvar(solicitacao);

        // Flash attribute → mensagem exibida UMA VEZ após o redirect
        flash.addFlashAttribute("sucesso", "Chamado aberto com sucesso! Em breve um técnico irá atendê-lo.");
        return "redirect:/solicitacao"; // Padrão PRG: Post → Redirect → Get
    }
}
