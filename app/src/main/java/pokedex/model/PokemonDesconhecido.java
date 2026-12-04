package pokedex.model;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Representa uma espécie de Pokémon presente no catálogo oficial de Kanto
 * (ainda não associada a um exemplar capturado específico).
 */
public class PokemonDesconhecido extends Pokemon {

    /**
     * Constrói uma espécie de Pokémon do catálogo.
     *
     * @param numero           Número oficial na Pokédex (1 a 151).
     * @param nome             Nome oficial da espécie.
     * @param tipos            Lista com 1 ou 2 tipos elementais.
     * @param ataque           Valor base de ataque.
     * @param defesa           Valor base de defesa.
     * @param peso             Peso médio em kg.
     * @param altura           Altura média em m.
     * @param generosPossiveis Gêneros possíveis para a espécie.
     * @param descricao        Descrição da espécie na Pokédex.
     */
    public PokemonDesconhecido(int numero, String nome, List<TipoPokemon> tipos, int ataque, int defesa,
                               double peso, double altura, Set<GeneroPokemon> generosPossiveis, String descricao) {
        super(numero, nome, tipos, ataque, defesa, peso, altura, generosPossiveis, descricao);
    }

    /**
     * Indica que este objeto representa apenas uma entrada do catálogo e não um exemplar capturado.
     *
     * @return sempre {@code false}.
     */
    @Override
    public boolean isCapturado() {
        return false;
    }

    /**
     * Formata os gêneros aceitos pela espécie como texto legível.
     *
     * @return Texto descrevendo os gêneros possíveis.
     */
    public String getGenerosPossiveisFormatados() {
        return getGenerosPossiveis().stream()
                .map(GeneroPokemon::toString)
                .collect(Collectors.joining(" / "));
    }

    /**
     * Retorna a ficha completa da espécie no catálogo da Pokédex.
     *
     * @return Texto formatado com os dados da espécie.
     */
    @Override
    public String getDetalhesCompletos() {
        return String.format(Locale.US,
                "#%03d - %s%n"
                        + "Tipo(s): %s%n"
                        + "Ataque: %d | Defesa: %d%n"
                        + "Peso: %.1f kg | Altura: %.1f m%n"
                        + "Gêneros possíveis: %s%n"
                        + "Descrição: %s",
                getNumero(),
                getNome(),
                getTiposFormatados(),
                getAtaque(),
                getDefesa(),
                getPeso(),
                getAltura(),
                getGenerosPossiveisFormatados(),
                getDescricao());
    }
}
