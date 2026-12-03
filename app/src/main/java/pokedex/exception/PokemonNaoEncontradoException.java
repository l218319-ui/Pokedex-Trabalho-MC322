package pokedex.exception;

/**
 * Exceção lançada quando uma busca no catálogo não encontra nenhum Pokémon
 * correspondente ao nome ou número informado.
 */
public class PokemonNaoEncontradoException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com uma mensagem descritiva do erro.
     *
     * @param mensagem Descrição do motivo pelo qual o Pokémon não foi encontrado.
     */
    public PokemonNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    /**
     * Cria a exceção com mensagem descritiva e causa original.
     *
     * @param mensagem Descrição do erro.
     * @param causa    Exceção original que motivou a falha.
     */
    public PokemonNaoEncontradoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
