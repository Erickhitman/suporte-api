package com.senai.suporte.suporte.controller;

import com.senai.suporte.suporte.model.Solicitacao;
import com.senai.suporte.suporte.service.PainelTecnicoService;
import com.senai.suporte.suporte.service.SolicitacaoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

public class PainelTecnicoController {
    /**
     * CONTROLLER: PainelTecnicoController
     *
     * Comparando com a versão original:
     *
     * ANTES (acoplado):
     *   → Acessava diretamente 2 repositórios
     *   → Tinha lógica de filtro (loops, if/else)
     *   → Tinha regras de negócio (verificar status antes de assumir)
     *   → Métodos POST duplicados para mesma URL
     *
     * AGORA (desacoplado):
     *   → Só chama Services
     *   → Cada método tem 5-10 linhas
     *   → Regras de negócio ficam no Service
     *   → Fácil de testar e de explicar
     */
    @Controller
    @RequestMapping("/painel")
    public class PainelTecnicoController {

        private final SolicitacaoService solicitacaoService;
        private final PainelTecnicoService painelTecnicoService;

        @Autowired
        public PainelTecnicoController(SolicitacaoService solicitacaoService,
                                       PainelTecnicoService painelTecnicoService) {
            this.solicitacaoService = solicitacaoService;
            this.painelTecnicoService = painelTecnicoService;
        }

        // =========================================================
        //  LISTAR / FILTRAR SOLICITAÇÕES
        // =========================================================

        /**
         * GET /painel → lista todas as solicitações (com filtro opcional)
         *
         * @RequestParam(required = false) → o parâmetro é opcional na URL.
         * Sem filtro:    GET /painel
         * Com filtro:    GET /painel?tipo=INFORMATICA&status=PENDENTE
         */
        @GetMapping
        public String listar(
                @RequestParam(required = false) Solicitacao.TipoProblema tipo,
                @RequestParam(required = false) Solicitacao.StatusSolicitacao status,
                Model model) {

            model.addAttribute("solicitacoes", solicitacaoService.filtrar(tipo, status));
            model.addAttribute("tipos", Solicitacao.TipoProblema.values());
            model.addAttribute("statusList", Solicitacao.StatusSolicitacao.values());
            model.addAttribute("filtroTipo", tipo);
            model.addAttribute("filtroStatus", status);
            return "painel/lista";
        }

        // =========================================================
        //  ASSUMIR SOLICITAÇÃO
        // =========================================================

        /** GET /painel/assumir/{id} → exibe formulário para o técnico preencher seus dados */
        @GetMapping("/assumir/{id}")
        public String exibirFormularioAssumir(@PathVariable Long id, Model model) {
            model.addAttribute("solicitacao", solicitacaoService.buscarPorId(id));
            return "painel/assumir";
        }

        /** POST /painel/assumir → processa o formulário e atualiza o banco */
        @PostMapping("/assumir")
        public String assumir(
                @RequestParam Long solicitacaoId,
                @RequestParam String tecnicoResponsavel,
                @RequestParam(required = false) String observacoes,
                RedirectAttributes flash) {

            try {
                painelTecnicoService.assumir(solicitacaoId, tecnicoResponsavel, observacoes);
                flash.addFlashAttribute("sucesso", "Solicitação assumida com sucesso!");
            } catch (IllegalStateException e) {
                flash.addFlashAttribute("erro", e.getMessage());
            }
            return "redirect:/painel";
        }

        // =========================================================
        //  CONCLUIR SOLICITAÇÃO
        // =========================================================

        /** POST /painel/concluir/{id} → marca a solicitação como concluída */
        @PostMapping("/concluir/{id}")
        public String concluir(@PathVariable Long id, RedirectAttributes flash) {
            try {
                painelTecnicoService.concluir(id);
                flash.addFlashAttribute("sucesso", "Solicitação concluída com sucesso!");
            } catch (IllegalStateException e) {
                flash.addFlashAttribute("erro", e.getMessage());
            }
            return "redirect:/painel";
        }

        // =========================================================
        //  EDITAR SOLICITAÇÃO
        // =========================================================

        /** GET /painel/editar/{id} → exibe formulário preenchido com os dados atuais */
        @GetMapping("/editar/{id}")
        public String exibirFormularioEditar(@PathVariable Long id, Model model) {
            model.addAttribute("solicitacao", solicitacaoService.buscarPorId(id));
            model.addAttribute("tipos", Solicitacao.TipoProblema.values());
            model.addAttribute("statusList", Solicitacao.StatusSolicitacao.values());
            return "painel/editar";
        }

        /** POST /painel/editar/{id} → salva as alterações */
        @PostMapping("/editar/{id}")
        public String salvarEdicao(
                @PathVariable Long id,
                @Valid @ModelAttribute Solicitacao solicitacao,
                BindingResult resultado,
                Model model,
                RedirectAttributes flash) {

            if (resultado.hasErrors()) {
                model.addAttribute("tipos", Solicitacao.TipoProblema.values());
                model.addAttribute("statusList", Solicitacao.StatusSolicitacao.values());
                return "painel/editar";
            }

            solicitacaoService.atualizar(id, solicitacao);
            flash.addFlashAttribute("sucesso", "Solicitação atualizada com sucesso!");
            return "redirect:/painel";
        }

        // =========================================================
        //  EXCLUIR SOLICITAÇÃO
        // =========================================================

        /** GET /painel/excluir/{id} → tela de confirmação antes de excluir */
        @GetMapping("/excluir/{id}")
        public String confirmarExclusao(@PathVariable Long id, Model model) {
            model.addAttribute("solicitacao", solicitacaoService.buscarPorId(id));
            return "painel/confirmar-exclusao";
        }

        /** POST /painel/excluir/{id} → confirma e executa a exclusão */
        @PostMapping("/excluir/{id}")
        public String excluir(@PathVariable Long id, RedirectAttributes flash) {
            solicitacaoService.excluir(id);
            flash.addFlashAttribute("sucesso", "Solicitação excluída com sucesso!");
            return "redirect:/painel";
        }
    }

}
