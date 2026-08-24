package com.senai.suporte.suporte.config;


import org.springframework.ui.Model ;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * TRATAMENTO GLOBAL DE ERROS
 *
 * @ControllerAdvice → este componente intercepta exceções lançadas
 * em QUALQUER controller da aplicação.
 *
 * Sem isso, qualquer RuntimeException causaria uma tela de erro 500
 * padrão do Tomcat. Com isso, o usuário vê uma página amigável.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public String handleRuntimeException(RuntimeException ex, Model model) {
        model.addAttribute("mensagemErro", ex.getMessage());
        return "erro";
    }
}
