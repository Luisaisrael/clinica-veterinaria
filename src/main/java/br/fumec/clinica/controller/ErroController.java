package br.fumec.clinica.controller;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import br.fumec.clinica.service.RegraNegocioException;

// pega as RegraNegocioException que não foram tratadas nos outros controllers
// (ex: alguém digita /tutores/999 na url e esse tutor não existe)
// e mostra uma página de erro amigável em vez da página branca do Spring
@ControllerAdvice
public class ErroController {

    @ExceptionHandler(RegraNegocioException.class)
    public ModelAndView tratarErro(RegraNegocioException e) {
        ModelAndView mv = new ModelAndView("erro");
        mv.addObject("erro", e.getMessage());
        return mv;
    }
}
