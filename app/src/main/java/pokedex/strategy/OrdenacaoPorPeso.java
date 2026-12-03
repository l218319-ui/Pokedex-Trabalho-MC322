package pokedex.strategy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import pokedex.model.Pokemon;

/**
 * Estratégia que ordena Pokémon pelo peso médio da espécie.
 */
public class OrdenacaoPorPeso implements EstrategiaOrdenacao {

    @Override
    public <T extends Pokemon> List<T> ordenar(List<T> pokemons, boolean crescente) {
        List<T> copia = new ArrayList<>(pokemons);
        Comparator<T> comparador = Comparator.comparingDouble(Pokemon::getPeso);
        if (!crescente) {
            comparador = comparador.reversed();
        }
        copia.sort(comparador.thenComparingInt(Pokemon::getNumero));
        return copia;
    }

    @Override
    public String getNomeCriterio() {
        return "Peso";
    }

    @Override
    public String toString() {
        return getNomeCriterio();
    }
}
