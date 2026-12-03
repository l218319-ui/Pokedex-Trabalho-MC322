package pokedex.persistence;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import pokedex.exception.ArquivoInvalidoException;
import pokedex.exception.CapturaInvalidaException;
import pokedex.exception.FalhaGravacaoException;
import pokedex.exception.PokemonNaoEncontradoException;
import pokedex.model.Catalogo;
import pokedex.model.GeneroPokemon;
import pokedex.model.PokemonConhecido;
import pokedex.model.PokemonDesconhecido;

/**
 * Repositório responsável por carregar e gravar a coleção pessoal do treinador
 * no arquivo {@code colecao.csv}, associando cada registro à sua espécie no {@link Catalogo}.
 */
public class ColecaoRepositorioCSV extends RepositorioCSV<PokemonConhecido> {

    /** Nome padrão do arquivo de persistência da coleção. */
    public static final String ARQUIVO_PADRAO = "colecao.csv";

    private static final String CABECALHO = "id;numero;genero;apelido;dataCaptura";
    private static final int TOTAL_COLUNAS = 5;

    private final Catalogo catalogo;

    /**
     * Cria o repositório de coleção vinculado ao catálogo de espécies carregado.
     *
     * @param catalogo Catálogo oficial usado para reconstruir cada Pokémon capturado.
     * @throws IllegalArgumentException Se o catálogo for nulo.
     */
    public ColecaoRepositorioCSV(Catalogo catalogo) {
        if (catalogo == null) {
            throw new IllegalArgumentException("O catálogo não pode ser nulo para o repositório da coleção.");
        }
        this.catalogo = catalogo;
    }

    /**
     * Carrega a coleção do arquivo informado.
     * Caso o arquivo ainda não exista (primeira execução), retorna uma lista vazia sem lançar erro.
     * Em caso de arquivo corrompido ou espécie desconhecida, lança {@link ArquivoInvalidoException}
     * sem apagar nem modificar o arquivo antigo.
     *
     * @param caminho Caminho do arquivo {@code colecao.csv}.
     * @return Lista de Pokémon capturados reconstruídos.
     * @throws ArquivoInvalidoException Se o arquivo existir mas estiver corrompido ou inválido.
     */
    public List<PokemonConhecido> carregar(Path caminho) throws ArquivoInvalidoException {
        if (caminho != null && !Files.exists(caminho)) {
            return new ArrayList<>();
        }
        return lerArquivo(caminho);
    }

    /**
     * Grava toda a coleção atual no arquivo informado.
     *
     * @param caminho  Caminho do arquivo {@code colecao.csv}.
     * @param pokemons Lista de Pokémon capturados a serem salvos.
     * @throws FalhaGravacaoException Se não for possível gravar o arquivo em disco.
     */
    public void salvar(Path caminho, List<PokemonConhecido> pokemons) throws FalhaGravacaoException {
        gravarArquivo(caminho, pokemons);
    }

    @Override
    protected String getCabecalho() {
        return CABECALHO;
    }

    @Override
    protected PokemonConhecido converterLinha(String linha, int numeroLinha) throws ArquivoInvalidoException {
        String[] colunas = linha.split(SEPARADOR, -1);
        if (colunas.length != TOTAL_COLUNAS) {
            throw new ArquivoInvalidoException(
                    "Linha " + numeroLinha + " da coleção mal formatada: esperado " + TOTAL_COLUNAS
                            + " colunas, encontrado " + colunas.length + ".");
        }

        try {
            String id = colunas[0].trim();
            int numero = Integer.parseInt(colunas[1].trim());
            GeneroPokemon genero = GeneroPokemon.fromString(colunas[2].trim());
            String apelido = colunas[3].trim();
            LocalDate dataCaptura = LocalDate.parse(colunas[4].trim());

            PokemonDesconhecido especie = catalogo.buscarPorNumero(numero);
            return new PokemonConhecido(id, especie, genero, apelido, dataCaptura);
        } catch (DateTimeParseException | IllegalArgumentException
                | PokemonNaoEncontradoException | CapturaInvalidaException e) {
            throw new ArquivoInvalidoException(
                    "Registro inválido na linha " + numeroLinha + " da coleção: " + e.getMessage(), e);
        }
    }

    @Override
    protected String formatarLinha(PokemonConhecido item) {
        return String.join(SEPARADOR,
                item.getId(),
                String.valueOf(item.getNumero()),
                item.getGenero().name(),
                item.getApelido(),
                item.getDataCaptura().toString());
    }
}
