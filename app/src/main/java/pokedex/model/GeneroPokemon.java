package pokedex.model;

/**
 * Representa os possíveis gêneros atribuídos a um Pokémon
 * no catálogo.
 */
public enum GeneroPokemon {

    MACHO("Macho", "♂"),
    FEMEA("Fêmea", "♀"),
    SEM_GENERO("Sem Gênero", "—");

    private final String descricao;
    private final String simbolo;

    /**
     * Construtor da enumeração para inicializar os atributos de cada gênero.
     *
     * @param descricao Nome para exibição ao usuário.
     * @param simbolo   Símbolo correspondente ao gênero.
     */
    GeneroPokemon(String descricao, String simbolo) {
        this.descricao = descricao;
        this.simbolo = simbolo;
    }

    /**
     * Retorna a descrição do gênero.
     *
     * @return Descrição.
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Retorna o símbolo associado ao gênero.
     *
     * @return Símbolo.
     */
    public String getSimbolo() {
        return simbolo;
    }

    /**
     * Indica se a constante representa um gênero definido.
     *
     * @return {@code true} se for {@link #MACHO} ou {@link #FEMEA}; {@code false} se for {@link #SEM_GENERO}.
     */
    public boolean possuiGeneroDefinido() {
        return this != SEM_GENERO;
    }

    /**
     * Converte uma string na constante correspondente de {@link GeneroPokemon},
     * ignorando maiúsculas/minúsculas e aceitando variações com ou sem acento/underscore.
     *
     * @param texto Texto representando o gênero.
     * @return A constante {@link GeneroPokemon} correspondente.
     * @throws IllegalArgumentException Se o texto for nulo, vazio ou inválido.
     */
    public static GeneroPokemon fromString(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O texto do gênero do Pokémon não pode ser nulo ou vazio.");
        }
        String normalizado = texto.trim();
        for (GeneroPokemon genero : values()) {
            if (genero.name().equalsIgnoreCase(normalizado)
                    || genero.descricao.equalsIgnoreCase(normalizado)
                    || genero.simbolo.equals(normalizado)) {
                return genero;
            }
        }
        throw new IllegalArgumentException("Gênero de Pokémon desconhecido: " + texto);
    }

    @Override
    public String toString() {
        return descricao + " (" + simbolo + ")";
    }
}
