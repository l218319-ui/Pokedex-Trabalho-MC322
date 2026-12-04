package pokedex.exception;

/**
 * Exceção lançada quando ocorre um problema ao carregar um arquivo CSV do sistema,
 * como arquivo ausente, linha mal formatada ou espécie desconhecida na coleção.
 */
public class ArquivoInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com uma mensagem descritiva do erro de leitura ou formato.
     *
     * @param mensagem Descrição do problema encontrado no arquivo.
     */
    public ArquivoInvalidoException(String mensagem) {
        super(mensagem);
    }

    /**
     * Cria a exceção com mensagem descritiva e causa original.
     *
     * @param mensagem Descrição do problema encontrado no arquivo.
     * @param causa    Exceção original lançada durante a leitura ou conversão dos dados.
     */
    public ArquivoInvalidoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
