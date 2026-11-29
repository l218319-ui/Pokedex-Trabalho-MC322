package pokedex.model;

import java.util.List;
import java.util.Set;

// Ta faltando coisa aqui, implemento dps, ass: Laura.
public class PokemonDesconhecido extends Pokemon {
    
    public PokemonDesconhecido(int numero, String nome, List<TipoPokemon> tipos, int ataque, int defesa, double peso,
            double altura, Set<GeneroPokemon> generosPossiveis, String descricao) {
        super(numero, nome, tipos, ataque, defesa, peso, altura, generosPossiveis, descricao);
    }

    @Override
    public String getDetalhesCompletos() {
        return null;
    }

    @Override
    public boolean isCapturado() {
        return false;
    }

}
