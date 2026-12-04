package pokedex.persistence;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import pokedex.exception.ArquivoInvalidoException;
import pokedex.model.GeneroPokemon;
import pokedex.model.PokemonDesconhecido;
import pokedex.model.TipoPokemon;

/**
 * Repositório responsável por carregar as 151 espécies de Pokémon do catálogo de Kanto
 * a partir de um arquivo CSV.
 */
public class CatalogoRepositorioCSV extends RepositorioCSV<PokemonDesconhecido> {

    /** Caminho padrão do catálogo empacotado nos recursos da aplicação. */
    public static final String RECURSO_PADRAO = "/data/catalogo_kanto.csv";

    private static final String CABECALHO = "numero;nome;tipos;ataque;defesa;peso;altura;generos;descricao";
    private static final int TOTAL_COLUNAS = 9;
    private static final int TOTAL_ESPECIES_KANTO = 151;

    /**
     * Carrega o catálogo padrão das 151 espécies empacotado em {@code resources}.
     *
     * @return Lista com as 151 espécies de Kanto.
     * @throws ArquivoInvalidoException Se o recurso estiver ausente, mal formatado ou incompleto.
     */
    public List<PokemonDesconhecido> carregarCatalogoPadrao() throws ArquivoInvalidoException {
        return carregarDoRecurso(RECURSO_PADRAO);
    }

    /**
     * Carrega o catálogo a partir de um recurso do classpath.
     *
     * @param caminhoRecurso Caminho absoluto do recurso (ex.: {@code "/data/catalogo_kanto.csv"}).
     * @return Lista validada de espécies.
     * @throws ArquivoInvalidoException Se o recurso não existir ou contiver dados inválidos.
     */
    public List<PokemonDesconhecido> carregarDoRecurso(String caminhoRecurso) throws ArquivoInvalidoException {
        InputStream fluxo = CatalogoRepositorioCSV.class.getResourceAsStream(caminhoRecurso);
        List<PokemonDesconhecido> especies = lerStream(fluxo, caminhoRecurso);
        validarCatalogoCompleto(especies);
        return especies;
    }

    /**
     * Carrega o catálogo a partir de um arquivo externo no sistema de arquivos.
     *
     * @param caminho Caminho do arquivo CSV.
     * @return Lista validada de espécies.
     * @throws ArquivoInvalidoException Se o arquivo estiver ausente, mal formatado ou com números duplicados.
     */
    public List<PokemonDesconhecido> carregar(Path caminho) throws ArquivoInvalidoException {
        List<PokemonDesconhecido> especies = lerArquivo(caminho);
        validarSemDuplicatas(especies);
        return especies;
    }

    private void validarCatalogoCompleto(List<PokemonDesconhecido> especies) throws ArquivoInvalidoException {
        validarSemDuplicatas(especies);
        if (especies.size() != TOTAL_ESPECIES_KANTO) {
            throw new ArquivoInvalidoException(
                    "O catálogo padrão deve conter exatamente " + TOTAL_ESPECIES_KANTO
                            + " espécies, mas foram encontradas " + especies.size() + ".");
        }
    }

    private void validarSemDuplicatas(List<PokemonDesconhecido> especies) throws ArquivoInvalidoException {
        if (especies.isEmpty()) {
            throw new ArquivoInvalidoException("O arquivo de catálogo não contém nenhuma espécie.");
        }
        Set<Integer> numerosVistos = new HashSet<>();
        for (PokemonDesconhecido pokemon : especies) {
            if (!numerosVistos.add(pokemon.getNumero())) {
                throw new ArquivoInvalidoException(
                        "Número de Pokémon duplicado no catálogo: #" + pokemon.getNumero());
            }
        }
    }

    @Override
    protected String getCabecalho() {
        return CABECALHO;
    }

    @Override
    protected PokemonDesconhecido converterLinha(String linha, int numeroLinha) throws ArquivoInvalidoException {
        String[] colunas = linha.split(SEPARADOR, -1);
        if (colunas.length != TOTAL_COLUNAS) {
            throw new ArquivoInvalidoException(
                    "Linha " + numeroLinha + " do catálogo mal formatada: esperado " + TOTAL_COLUNAS
                            + " colunas, encontrado " + colunas.length + ".");
        }

        try {
            int numero = Integer.parseInt(colunas[0].trim());
            String nome = colunas[1].trim();
            List<TipoPokemon> tipos = parseTipos(colunas[2]);
            int ataque = Integer.parseInt(colunas[3].trim());
            int defesa = Integer.parseInt(colunas[4].trim());
            double peso = Double.parseDouble(colunas[5].trim());
            double altura = Double.parseDouble(colunas[6].trim());
            Set<GeneroPokemon> generos = parseGeneros(colunas[7]);
            String descricao = colunas[8].trim();

            return new PokemonDesconhecido(numero, nome, tipos, ataque, defesa, peso, altura, generos, descricao);
        } catch (IllegalArgumentException e) {
            throw new ArquivoInvalidoException(
                    "Dados inválidos na linha " + numeroLinha + " do catálogo: " + e.getMessage(), e);
        }
    }

    @Override
    protected String formatarLinha(PokemonDesconhecido item) {
        String tipos = item.getTipos().stream()
                .map(TipoPokemon::name)
                .collect(Collectors.joining("|"));
        String generos = item.getGenerosPossiveis().stream()
                .map(GeneroPokemon::name)
                .collect(Collectors.joining("|"));
        return String.format(Locale.US, "%d;%s;%s;%d;%d;%.1f;%.1f;%s;%s",
                item.getNumero(),
                item.getNome(),
                tipos,
                item.getAtaque(),
                item.getDefesa(),
                item.getPeso(),
                item.getAltura(),
                generos,
                item.getDescricao());
    }

    private List<TipoPokemon> parseTipos(String texto) {
        List<TipoPokemon> tipos = new ArrayList<>();
        for (String parte : texto.split("\\|")) {
            if (!parte.isBlank()) {
                tipos.add(TipoPokemon.fromString(parte));
            }
        }
        return tipos;
    }

    private Set<GeneroPokemon> parseGeneros(String texto) {
        Set<GeneroPokemon> generos = EnumSet.noneOf(GeneroPokemon.class);
        for (String parte : texto.split("\\|")) {
            if (!parte.isBlank()) {
                generos.add(GeneroPokemon.fromString(parte));
            }
        }
        return generos;
    }
}
