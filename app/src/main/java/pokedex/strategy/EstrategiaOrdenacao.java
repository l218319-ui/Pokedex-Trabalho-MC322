package pokedex.strategy;

import java.util.List;

import pokedex.model.Pokemon;

/**
 * Interface do padrão de projeto Strategy para ordenação polimórfica de listas de Pokémon
 * (tanto no catálogo quanto na coleção), sem alterar a lista original.
 */
public interface EstrategiaOrdenacao {

    /**
     * Retorna uma nova lista contendo os mesmos Pokémon ordenados conforme o critério da estratégia.
     *
     * @param <T>       Tipo concreto que estende {@link Pokemon}.
     * @param pokemons  Lista de Pokémon a ser ordenada (não é modificada).
     * @param crescente {@code true} para ordem crescente; {@code false} para decrescente.
     * @return Nova lista ordenada.
     */
    <T extends Pokemon> List<T> ordenar(List<T> pokemons, boolean crescente);

    /**
     * Retorna o nome legível do critério para exibição na interface gráfica.
     *
     * @return Nome do critério de ordenação.
     */
    String getNomeCriterio();
}
