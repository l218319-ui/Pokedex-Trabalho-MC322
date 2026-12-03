package pokedex.exception;

/**
 * Exceção lançada quando os dados informados para registrar a captura de um Pokémon
 * são inválidos, como apelido com mais de 12 caracteres ou gênero incompatível com a espécie.
 */
public class CapturaInvalidaException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com uma mensagem descritiva do erro de validação.
     *
     * @param mensagem Descrição do motivo da captura inválida.
     */
    public CapturaInvalidaException(String mensagem) {
        super(mensagem);
    }

    /**
     * Cria a exceção com mensagem descritiva e causa original.
     *
     * @param mensagem Descrição do erro.
     * @param causa    Exceção original que motivou a falha.
     */
    public CapturaInvalidaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
