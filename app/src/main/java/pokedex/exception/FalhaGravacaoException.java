package pokedex.exception;

/**
 * Exceção lançada quando não é possível gravar os dados da coleção no arquivo
 * {@code colecao.csv}, por exemplo devido a falta de permissão ou falha de escrita em disco.
 */
public class FalhaGravacaoException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Cria a exceção com uma mensagem descritiva da falha de gravação.
     *
     * @param mensagem Descrição do erro ocorrido ao salvar o arquivo.
     */
    public FalhaGravacaoException(String mensagem) {
        super(mensagem);
    }

    /**
     * Cria a exceção com mensagem descritiva e causa original.
     *
     * @param mensagem Descrição do erro ocorrido ao salvar o arquivo.
     * @param causa    Exceção original lançada durante a operação de escrita.
     */
    public FalhaGravacaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
