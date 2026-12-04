package pokedex.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import pokedex.exception.CapturaInvalidaException;
import pokedex.model.GeneroPokemon;
import pokedex.model.PokemonConhecido;
import pokedex.model.PokemonDesconhecido;
import pokedex.model.TipoPokemon;

class EstrategiaOrdenacaoTest {

    private List<PokemonDesconhecido> criarAmostra() {
        PokemonDesconhecido onix = new PokemonDesconhecido(
                95, "Onix", List.of(TipoPokemon.PEDRA, TipoPokemon.TERRA),
                45, 160, 210.0, 8.8, EnumSet.of(GeneroPokemon.MACHO, GeneroPokemon.FEMEA), "Cobra de pedra.");
        PokemonDesconhecido abra = new PokemonDesconhecido(
                63, "Abra", List.of(TipoPokemon.PSIQUICO),
                20, 15, 19.5, 0.9, EnumSet.of(GeneroPokemon.MACHO, GeneroPokemon.FEMEA), "Psíquico.");
        PokemonDesconhecido machamp = new PokemonDesconhecido(
                68, "Machamp", List.of(TipoPokemon.LUTADOR),
                130, 80, 130.0, 1.6, EnumSet.of(GeneroPokemon.MACHO, GeneroPokemon.FEMEA), "Lutador.");
        return List.of(onix, abra, machamp);
    }

    @Test
    void deveOrdenarPorTodosOsCriteriosSemModificarListaOriginal() {
        List<PokemonDesconhecido> original = criarAmostra();

        List<PokemonDesconhecido> porNumero = new OrdenacaoPorNumero().ordenar(original, true);
        assertEquals(List.of(63, 68, 95), porNumero.stream().map(PokemonDesconhecido::getNumero).toList());

        List<PokemonDesconhecido> porNomeDesc = new OrdenacaoPorNome().ordenar(original, false);
        assertEquals(List.of("Onix", "Machamp", "Abra"), porNomeDesc.stream().map(PokemonDesconhecido::getNome).toList());

        List<PokemonDesconhecido> porAtaqueDesc = new OrdenacaoPorAtaque().ordenar(original, false);
        assertEquals("Machamp", porAtaqueDesc.get(0).getNome());

        List<PokemonDesconhecido> porDefesaDesc = new OrdenacaoPorDefesa().ordenar(original, false);
        assertEquals("Onix", porDefesaDesc.get(0).getNome());

        List<PokemonDesconhecido> porPesoAsc = new OrdenacaoPorPeso().ordenar(original, true);
        assertEquals("Abra", porPesoAsc.get(0).getNome());

        List<PokemonDesconhecido> porAlturaDesc = new OrdenacaoPorAltura().ordenar(original, false);
        assertEquals("Onix", porAlturaDesc.get(0).getNome());

        // Garante que a lista original não foi alterada
        assertEquals(95, original.get(0).getNumero());
    }

    @Test
    void deveFuncionarPolimorficamenteComPokemonConhecido() throws CapturaInvalidaException {
        List<PokemonDesconhecido> amostra = criarAmostra();
        List<PokemonConhecido> capturados = List.of(
                new PokemonConhecido(amostra.get(0), GeneroPokemon.MACHO, "Pedrao"),
                new PokemonConhecido(amostra.get(1), GeneroPokemon.FEMEA, "Mente"),
                new PokemonConhecido(amostra.get(2), GeneroPokemon.MACHO, "Forca")
        );

        EstrategiaOrdenacao estrategia = new OrdenacaoPorAtaque();
        List<PokemonConhecido> ordenados = estrategia.ordenar(capturados, false);
        assertEquals("Machamp", ordenados.get(0).getNome());
        assertEquals("Abra", ordenados.get(2).getNome());
    }
}
