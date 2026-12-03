package pokedex.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import pokedex.exception.CapturaInvalidaException;

/**
 * Representa um exemplar de Pokémon efetivamente capturado pelo treinador,
 * contendo identificador único, gênero escolhido, apelido opcional e data da captura.
 */
public final class PokemonConhecido extends Pokemon {

    /** Comprimento máximo permitido para o apelido de um Pokémon capturado. */
    public static final int TAMANHO_MAXIMO_APELIDO = 12;

    private static final DateTimeFormatter FORMATADOR_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String id;
    private final GeneroPokemon genero;
    private final String apelido;
    private final LocalDate dataCaptura;

    /**
     * Cria um novo exemplar capturado a partir de uma espécie do catálogo,
     * gerando identificador único e registrando a data atual.
     *
     * @param especie Espécie de referência do catálogo.
     * @param genero  Gênero do exemplar capturado.
     * @param apelido Apelido opcional (até 12 caracteres).
     * @throws CapturaInvalidaException Se o gênero for inválido para a espécie ou o apelido exceder o limite.
     */
    public PokemonConhecido(Pokemon especie, GeneroPokemon genero, String apelido)
            throws CapturaInvalidaException {
        this(UUID.randomUUID().toString(), especie, genero, apelido, LocalDate.now());
    }

    /**
     * Reconstrói um exemplar capturado com todos os dados explícitos (usado na leitura de arquivo).
     *
     * @param id          Identificador único do exemplar.
     * @param especie     Espécie de referência do catálogo.
     * @param genero      Gênero do exemplar capturado.
     * @param apelido     Apelido opcional (até 12 caracteres).
     * @param dataCaptura Data em que o Pokémon foi capturado.
     * @throws CapturaInvalidaException Se o gênero for inválido, o apelido for longo demais ou os dados forem nulos.
     */
    public PokemonConhecido(String id, Pokemon especie, GeneroPokemon genero, String apelido, LocalDate dataCaptura)
            throws CapturaInvalidaException {
        this(id,
                validarEspecie(especie).getNumero(),
                especie.getNome(),
                especie.getTipos(),
                especie.getAtaque(),
                especie.getDefesa(),
                especie.getPeso(),
                especie.getAltura(),
                especie.getGenerosPossiveis(),
                especie.getDescricao(),
                genero,
                apelido,
                dataCaptura);
    }

    /**
     * Constrói um exemplar capturado informando diretamente todos os atributos da espécie e da captura.
     *
     * @param id               Identificador único do exemplar.
     * @param numero           Número oficial na Pokédex (1 a 151).
     * @param nome             Nome oficial da espécie.
     * @param tipos            Lista com 1 ou 2 tipos elementais.
     * @param ataque           Valor base de ataque.
     * @param defesa           Valor base de defesa.
     * @param peso             Peso médio em kg.
     * @param altura           Altura média em m.
     * @param generosPossiveis Conjunto de gêneros aceitos pela espécie.
     * @param descricao        Descrição da espécie na Pokédex.
     * @param genero           Gênero do exemplar capturado.
     * @param apelido          Apelido opcional (até 12 caracteres).
     * @param dataCaptura      Data em que o Pokémon foi capturado.
     * @throws CapturaInvalidaException Se algum dado específico da captura for inválido.
     */
    public PokemonConhecido(String id, int numero, String nome, List<TipoPokemon> tipos, int ataque, int defesa,
                            double peso, double altura, Set<GeneroPokemon> generosPossiveis, String descricao,
                            GeneroPokemon genero, String apelido, LocalDate dataCaptura)
            throws CapturaInvalidaException {
        super(numero, nome, tipos, ataque, defesa, peso, altura, generosPossiveis, descricao);

        if (id == null || id.isBlank()) {
            throw new CapturaInvalidaException("O identificador do Pokémon capturado não pode ser vazio.");
        }
        if (genero == null || !isGeneroValido(genero)) {
            throw new CapturaInvalidaException(
                    "O gênero informado não é permitido para a espécie " + getNome() + ".");
        }
        String apelidoLimpo = (apelido == null) ? "" : apelido.trim();
        if (apelidoLimpo.length() > TAMANHO_MAXIMO_APELIDO) {
            throw new CapturaInvalidaException(
                    "O apelido não pode ultrapassar " + TAMANHO_MAXIMO_APELIDO + " caracteres.");
        }
        if (apelidoLimpo.contains(";") || apelidoLimpo.contains("\n") || apelidoLimpo.contains("\r")) {
            throw new CapturaInvalidaException(
                    "O apelido não pode conter ponto e vírgula (;) ou quebras de linha.");
        }
        if (dataCaptura == null) {
            throw new CapturaInvalidaException("A data da captura não pode ser nula.");
        }

        this.id = id.trim();
        this.genero = genero;
        this.apelido = apelidoLimpo;
        this.dataCaptura = dataCaptura;
    }

    private static Pokemon validarEspecie(Pokemon especie) throws CapturaInvalidaException {
        if (especie == null) {
            throw new CapturaInvalidaException("A espécie do Pokémon não pode ser nula.");
        }
        return especie;
    }

    /**
     * Retorna o identificador único deste exemplar na coleção.
     *
     * @return ID único do exemplar.
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna o gênero atribuído a este exemplar capturado.
     *
     * @return Gênero do Pokémon.
     */
    public GeneroPokemon getGenero() {
        return genero;
    }

    /**
     * Retorna o apelido dado ao Pokémon (string vazia se não houver apelido).
     *
     * @return Apelido do exemplar.
     */
    public String getApelido() {
        return apelido;
    }

    /**
     * Indica se o treinador atribuiu um apelido a este exemplar.
     *
     * @return {@code true} se o apelido não for vazio.
     */
    public boolean possuiApelido() {
        return !apelido.isEmpty();
    }

    /**
     * Retorna o apelido para exibição, ou um traço caso não tenha sido definido.
     *
     * @return Apelido ou {@code "—"}.
     */
    public String getApelidoExibicao() {
        return possuiApelido() ? apelido : "—";
    }

    /**
     * Retorna a data em que o Pokémon foi capturado.
     *
     * @return Data da captura.
     */
    public LocalDate getDataCaptura() {
        return dataCaptura;
    }

    /**
     * Retorna a data da captura formatada no padrão brasileiro ({@code dd/MM/yyyy}).
     *
     * @return Data formatada.
     */
    public String getDataCapturaFormatada() {
        return dataCaptura.format(FORMATADOR_DATA);
    }

    /**
     * Indica que este objeto representa um exemplar já capturado pelo treinador.
     *
     * @return sempre {@code true}.
     */
    @Override
    public boolean isCapturado() {
        return true;
    }

    /**
     * Retorna a ficha completa do Pokémon capturado, incluindo apelido, gênero e data da captura.
     *
     * @return Texto formatado com todos os detalhes do exemplar.
     */
    @Override
    public String getDetalhesCompletos() {
        return String.format(Locale.US,
                "#%03d - %s%n"
                        + "Apelido: %s%n"
                        + "Tipo(s): %s%n"
                        + "Gênero: %s%n"
                        + "Ataque: %d | Defesa: %d%n"
                        + "Peso: %.1f kg | Altura: %.1f m%n"
                        + "Data da captura: %s%n"
                        + "Descrição: %s",
                getNumero(),
                getNome(),
                getApelidoExibicao(),
                getTiposFormatados(),
                genero.toString(),
                getAtaque(),
                getDefesa(),
                getPeso(),
                getAltura(),
                getDataCapturaFormatada(),
                getDescricao());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PokemonConhecido outro)) return false;
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        if (possuiApelido()) {
            return String.format("#%03d - %s \"%s\" (%s)", getNumero(), getNome(), apelido, genero.getSimbolo());
        }
        return String.format("#%03d - %s (%s)", getNumero(), getNome(), genero.getSimbolo());
    }
}
