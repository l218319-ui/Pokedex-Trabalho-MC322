package pokedex.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import pokedex.exception.ArquivoInvalidoException;
import pokedex.exception.CapturaInvalidaException;
import pokedex.exception.PokemonNaoEncontradoException;
import pokedex.persistence.CatalogoRepositorioCSV;

class CatalogoEColecaoTest {

    private static Catalogo catalogo;

    @BeforeAll
    static void carregarCatalogo() throws ArquivoInvalidoException {
        CatalogoRepositorioCSV repo = new CatalogoRepositorioCSV();
        catalogo = new Catalogo(repo.carregarCatalogoPadrao());
    }

    @Test
    void deveConterTodasAs151EspeciesDeKanto() throws PokemonNaoEncontradoException {
        assertEquals(151, catalogo.getTotalEspecies());
        assertEquals("Bulbasaur", catalogo.buscarPorNumero(1).getNome());
        assertEquals("Pikachu", catalogo.buscarPorNumero(25).getNome());
        assertEquals("Mew", catalogo.buscarPorNumero(151).getNome());
    }

    @Test
    void deveBuscarEspeciePorNomeCaseInsensitiveENumero() throws PokemonNaoEncontradoException {
        assertEquals(25, catalogo.buscarPorTexto("pIkAcHu").getNumero());
        assertEquals("Charizard", catalogo.buscarPorTexto("6").getNome());
        assertEquals("Charizard", catalogo.buscarPorTexto("#006").getNome());

        assertThrows(PokemonNaoEncontradoException.class, () -> catalogo.buscarPorTexto(""));
        assertThrows(PokemonNaoEncontradoException.class, () -> catalogo.buscarPorTexto("0"));
        assertThrows(PokemonNaoEncontradoException.class, () -> catalogo.buscarPorTexto("152"));
        assertThrows(PokemonNaoEncontradoException.class, () -> catalogo.buscarPorTexto("Chikorita"));
    }

    @Test
    void deveGerenciarColecaoResumoEFiltros() throws PokemonNaoEncontradoException, CapturaInvalidaException {
        Colecao colecao = new Colecao();
        assertTrue(colecao.estaVazia());

        PokemonConhecido bulbasaur = new PokemonConhecido(
                catalogo.buscarPorNumero(1), GeneroPokemon.MACHO, "Folha");
        PokemonConhecido pikachu1 = new PokemonConhecido(
                catalogo.buscarPorNumero(25), GeneroPokemon.MACHO, "Sparky");
        PokemonConhecido pikachu2 = new PokemonConhecido(
                catalogo.buscarPorNumero(25), GeneroPokemon.FEMEA, "");

        colecao.adicionar(bulbasaur);
        colecao.adicionar(pikachu1);
        colecao.adicionar(pikachu2);

        assertFalse(colecao.estaVazia());
        assertEquals(3, colecao.getTotalCapturados());
        assertEquals(2, colecao.getTotalEspeciesDistintas());
        assertEquals(2, colecao.contarPorEspecie(25));
        assertTrue(colecao.possuiEspecie(1));
        assertFalse(colecao.possuiEspecie(4));

        Map<TipoPokemon, Integer> porTipo = colecao.contarPorTipo();
        assertEquals(1, porTipo.get(TipoPokemon.PLANTA));
        assertEquals(1, porTipo.get(TipoPokemon.VENENO));
        assertEquals(2, porTipo.get(TipoPokemon.ELETRICO));

        // Filtros combinados (F04)
        assertEquals(1, colecao.filtrar(TipoPokemon.ELETRICO, GeneroPokemon.FEMEA, "").size());
        assertEquals(1, colecao.filtrar(null, null, "spark").size());
        assertTrue(colecao.filtrar(TipoPokemon.FOGO, null, "").isEmpty());

        // Filtros do catálogo com situação (F14)
        List<PokemonDesconhecido> capturadosNoCatalogo = catalogo.filtrar(null, "", Boolean.TRUE, colecao);
        assertEquals(2, capturadosNoCatalogo.size());
        List<PokemonDesconhecido> naoCapturadosNoCatalogo = catalogo.filtrar(null, "", Boolean.FALSE, colecao);
        assertEquals(149, naoCapturadosNoCatalogo.size());

        // Remover apenas o exemplar escolhido (F05)
        assertTrue(colecao.remover(pikachu1));
        assertEquals(2, colecao.getTotalCapturados());
        assertEquals(1, colecao.contarPorEspecie(25));
    }
}
