package pokedex.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Classe abstrata que modela as características de um Pokémon
 * da primeira geração no sistema da Pokédex.
 * <p>
 * Define atributos comuns, validações de integridade no construtor, encapsulamento
 * estrito com cópias defensivas e contratos abstratos para especialização nas subclasses
 * (como {@code PokemonDesconhecido} no catálogo e {@code PokemonCapturado} na coleção).
 * </p>
 */
public abstract class Pokemon implements Comparable<Pokemon> {

    private final int numero;
    private final String nome;
    private final List<TipoPokemon> tipos;
    private final int ataque;
    private final int defesa;
    private final double peso;
    private final double altura;
    private final Set<GeneroPokemon> generosPossiveis;
    private final String descricao;

    /**
     * Constrói uma instância base de Pokémon validando todas as invariantes do domínio.
     *
     * @param numero           Número oficial na Pokédex de Kanto (deve estar entre 1 e 151).
     * @param nome             Nome oficial da espécie (não pode ser nulo ou vazio).
     * @param tipos            Lista contendo 1 ou 2 tipos elementais ({@link TipoPokemon}).
     * @param ataque           Valor base de ataque (não negativo).
     * @param defesa           Valor base de defesa (não negativo).
     * @param peso             Peso médio da espécie em quilogramas (deve ser maior que zero).
     * @param altura           Altura média da espécie em metros (deve ser maior que zero).
     * @param generosPossiveis Conjunto de gêneros válidos para a espécie ({@link GeneroPokemon}).
     * @param descricao        Texto descritivo da entrada na Pokédex.
     * @throws IllegalArgumentException Se qualquer parâmetro violar os limites válidos da Pokédex.
     */
    protected Pokemon(int numero, String nome, List<TipoPokemon> tipos, int ataque, int defesa,
                      double peso, double altura, Set<GeneroPokemon> generosPossiveis, String descricao) {
        if (numero < 1 || numero > 151) {
            throw new IllegalArgumentException("O número da Pokédex deve estar entre 1 e 151. Recebido: " + numero);
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do Pokémon não pode ser nulo ou vazio.");
        }
        if (tipos == null || tipos.isEmpty() || tipos.size() > 2) {
            throw new IllegalArgumentException("Um Pokémon deve possuir 1 ou 2 tipos válidos.");
        }
        if (ataque < 0 || defesa < 0) {
            throw new IllegalArgumentException("Os atributos de ataque e defesa não podem ser negativos.");
        }
        if (peso <= 0 || altura <= 0) {
            throw new IllegalArgumentException("Peso e altura devem ser valores positivos.");
        }
        if (generosPossiveis == null || generosPossiveis.isEmpty()) {
            throw new IllegalArgumentException("A espécie deve possuir ao menos uma configuração de gênero.");
        }

        this.numero = numero;
        this.nome = nome.trim();
        this.tipos = List.copyOf(tipos); // Cópia defensiva imutável
        this.ataque = ataque;
        this.defesa = defesa;
        this.peso = peso;
        this.altura = altura;
        this.generosPossiveis = Collections.unmodifiableSet(EnumSet.copyOf(generosPossiveis));
        this.descricao = (descricao == null) ? "" : descricao.trim();
    }

    /**
     * Retorna o número oficial do Pokémon na Pokédex de Kanto (1 a 151).
     *
     * @return Número identificador da espécie.
     */
    public int getNumero() {
        return numero;
    }

    /**
     * Retorna o nome oficial da espécie.
     *
     * @return Nome do Pokémon.
     */
    public String getNome() {
        return nome;
    }

    /**
     * Retorna uma lista imutável contendo os tipos elementais do Pokémon.
     *
     * @return Lista não modificável de {@link TipoPokemon}.
     */
    public List<TipoPokemon> getTipos() {
        return tipos;
    }

    /**
     * Retorna o tipo primário do Pokémon.
     *
     * @return Primeiro {@link TipoPokemon} registrado.
     */
    public TipoPokemon getTipoPrimario() {
        return tipos.get(0);
    }

    /**
     * Verifica se o Pokémon possui um segundo tipo elemental.
     *
     * @return {@code true} se houver dois tipos; {@code false} caso contrário.
     */
    public boolean possuiTipoSecundario() {
        return tipos.size() > 1;
    }

    /**
     * Retorna o valor base de ataque.
     *
     * @return Pontos de ataque.
     */
    public int getAtaque() {
        return ataque;
    }

    /**
     * Retorna o valor base de defesa.
     *
     * @return Pontos de defesa.
     */
    public int getDefesa() {
        return defesa;
    }

    /**
     * Retorna o peso médio em quilogramas.
     *
     * @return Peso em kg.
     */
    public double getPeso() {
        return peso;
    }

    /**
     * Retorna a altura média em metros.
     *
     * @return Altura em metros.
     */
    public double getAltura() {
        return altura;
    }

    /**
     * Retorna o conjunto imutável de gêneros possíveis para esta espécie.
     *
     * @return Conjunto não modificável de {@link GeneroPokemon}.
     */
    public Set<GeneroPokemon> getGenerosPossiveis() {
        return generosPossiveis;
    }

    /**
     * Verifica se um determinado gênero é permitido para esta espécie.
     *
     * @param genero Gênero a ser validado.
     * @return {@code true} se o gênero pertencer ao conjunto de gêneros possíveis da espécie.
     */
    public boolean isGeneroValido(GeneroPokemon genero) {
        return genero != null && generosPossiveis.contains(genero);
    }

    /**
     * Retorna a descrição enciclopédica registrada na Pokédex.
     *
     * @return Texto descritivo da espécie.
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Formata os tipos do Pokémon como texto legível (ex.: "Planta / Veneno" ou "Fogo").
     *
     * @return Representação textual dos tipos para exibição em tabelas e visores.
     */
    public String getTiposFormatados() {
        if (tipos.size() == 1) {
            return tipos.get(0).getNomeExibicao();
        }
        return tipos.get(0).getNomeExibicao() + " / " + tipos.get(1).getNomeExibicao();
    }

    /**
     * Indica se o Pokémon representa um exemplar já capturado pelo treinador.
     *
     * @return {@code true} se for um exemplar capturado; {@code false} se for apenas catálogo.
     */
    public abstract boolean isCapturado();

    /**
     * Retorna uma ficha detalhada formatada de acordo com a especialização da subclasse
     * (catálogo selvagem ou exemplar capturado com apelido e data).
     *
     * @return Texto formatado com os detalhes completos do Pokémon.
     */
    public abstract String getDetalhesCompletos();

    /**
     * Define a ordenação natural dos Pokémon com base no número oficial da Pokédex (crescente).
     *
     * @param outro Outro objeto {@link Pokemon} a ser comparado.
     * @return Valor negativo, zero ou positivo conforme a ordem numérica.
     */
    @Override
    public int compareTo(Pokemon outro) {
        return Integer.compare(this.numero, outro.numero);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pokemon pokemon)) return false;
        return numero == pokemon.numero && Objects.equals(nome, pokemon.nome);
    }

    @Override
    public int hashCode() {
        return Objects.hash(numero, nome);
    }

    @Override
    public String toString() {
        return String.format("#%03d - %s (%s)", numero, nome, getTiposFormatados());
    }
}
