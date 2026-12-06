package br.fumec.clinica.service;

/**
 * Exceção lançada pelos services quando uma regra de negócio é violada
 * O controller captura essa exceção e mostra a mensagem na tela.
 */
public class RegraNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
