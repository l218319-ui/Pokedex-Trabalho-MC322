package pokedex.model;

/**
 * Representa os tipos elementais dos Pokémon da primeira geração
 * e a correspondente cor do tipo.
 */
public enum TipoPokemon {

    NORMAL("Normal", "#A8A77A"),
    FOGO("Fogo", "#EE8130"),
    AGUA("Água", "#6390F0"),
    PLANTA("Planta", "#7AC74C"),
    ELETRICO("Elétrico", "#F7D02C"),
    GELO("Gelo", "#96D9D6"),
    LUTADOR("Lutador", "#C22E28"),
    VENENO("Veneno", "#A33EA1"),
    TERRA("Terra", "#E2BF65"),
    VOADOR("Voador", "#A98FF3"),
    PSIQUICO("Psíquico", "#F95587"),
    INSETO("Inseto", "#A6B91A"),
    PEDRA("Pedra", "#B6A136"),
    FANTASMA("Fantasma", "#735797"),
    DRAGAO("Dragão", "#6F35FC");

    private final String nomeExibicao;
    private final String corHex;

    /**
     * Construtor privado da enumeração para inicializar os atributos.
     *
     * @param nomeExibicao Nome para exibição na interface.
     * @param corHex       Código hexadecimal da cor do tipo.
     */
    TipoPokemon(String nomeExibicao, String corHex) {
        this.nomeExibicao = nomeExibicao;
        this.corHex = corHex;
    }

    /**
     * Retorna o nome do tipo para exibição ao usuário.
     *
     * @return Nome do tipo.
     */
    public String getNomeExibicao() {
        return nomeExibicao;
    }

    /**
     * Retorna o código hexadecimal da cor associada ao tipo, útil para estilização CSS no JavaFX.
     *
     * @return String no formato hexadecimal.
     */
    public String getCorHex() {
        return corHex;
    }

    /**
     * Converte uma string na constante correspondente de {@link TipoPokemon}, 
     * ignorando diferenças entre maiúsculas, minúsculas e espaços extras.
     *
     * @param texto Texto representando o nome do tipo.
     * @return A constante {@link TipoPokemon} correspondente.
     * @throws IllegalArgumentException Se o texto for nulo, vazio ou não corresponder a nenhum tipo válido.
     */
    public static TipoPokemon fromString(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("O texto do tipo de Pokémon não pode ser nulo ou vazio.");
        }
        String normalizado = texto.trim();
        for (TipoPokemon tipo : values()) {
            if (tipo.name().equalsIgnoreCase(normalizado) || tipo.nomeExibicao.equalsIgnoreCase(normalizado)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo de Pokémon desconhecido: " + texto);
    }

    @Override
    public String toString() {
        return nomeExibicao;
    }
}
