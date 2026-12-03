package pokedex.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pokedex.exception.ArquivoInvalidoException;
import pokedex.exception.CapturaInvalidaException;
import pokedex.exception.FalhaGravacaoException;
import pokedex.exception.PokemonNaoEncontradoException;
import pokedex.model.Catalogo;
import pokedex.model.Colecao;
import pokedex.model.GeneroPokemon;
import pokedex.model.PokemonConhecido;
import pokedex.model.PokemonDesconhecido;
import pokedex.model.TipoPokemon;
import pokedex.persistence.ColecaoRepositorioCSV;
import pokedex.strategy.OrdenacaoPorAtaque;

class PokedexControllerTest {

    @Test
    void deveExecutarFluxoCompletoDeCapturaListagemLibertacaoEPersistencia(@TempDir Path dirTemp)
            throws ArquivoInvalidoException, PokemonNaoEncontradoException,
            CapturaInvalidaException, FalhaGravacaoException {
        Path arquivoColecao = dirTemp.resolve("colecao.csv");
        Catalogo catalogo = PokedexController.carregarCatalogoPadrao();
        Colecao colecao = PokedexController.carregarColecao(catalogo, arquivoColecao);

        PokedexController controller = new PokedexController(
                catalogo, colecao, new ColecaoRepositorioCSV(catalogo), arquivoColecao);

        assertTrue(controller.isColecaoVazia());

        PokemonDesconhecido charmander = controller.buscarEspecie("charmander");
        PokemonDesconhecido dragonite = controller.buscarEspecie("149");

        PokemonConhecido c1 = controller.capturarPokemon(charmander, GeneroPokemon.MACHO, "Foguinho");
        controller.capturarPokemon(dragonite, GeneroPokemon.FEMEA, "Draco");

        assertEquals(2, controller.getTotalCapturados());
        assertEquals(2, controller.getTotalEspeciesCapturadas());

        // Ordena por ataque decrescente sem alterar coleção salva
        List<PokemonConhecido> ordenados = controller.listarColecao(
                null, null, "", new OrdenacaoPorAtaque(), false);
        assertEquals("Dragonite", ordenados.get(0).getNome());

        // Recarrega do CSV para confirmar persistência
        Colecao recarregada = PokedexController.carregarColecao(catalogo, arquivoColecao);
        assertEquals(2, recarregada.getTotalCapturados());

        // Liberta um Pokémon e verifica persistência
        assertTrue(controller.libertarPokemon(c1));
        assertEquals(1, controller.getTotalCapturados());
        assertEquals(1, PokedexController.carregarColecao(catalogo, arquivoColecao).getTotalCapturados());

        // Filtra catálogo por tipo Dragão e apenas capturados
        List<PokemonDesconhecido> dragoesCapturados = controller.listarCatalogo(
                TipoPokemon.DRAGAO, "", Boolean.TRUE, null, true);
        assertEquals(1, dragoesCapturados.size());
        assertEquals("Dragonite", dragoesCapturados.get(0).getNome());
    }

    @Test
    void deveManterPokemonNaMemoriaQuandoGravacaoFalhar(@TempDir Path dirTemp)
            throws ArquivoInvalidoException, PokemonNaoEncontradoException {
        Catalogo catalogo = PokedexController.carregarCatalogoPadrao();
        Colecao colecao = new Colecao();

        // Passa o diretório como caminho de arquivo para provocar FalhaGravacaoException
        PokedexController controller = new PokedexController(
                catalogo, colecao, new ColecaoRepositorioCSV(catalogo), dirTemp);

        PokemonDesconhecido eevee = controller.buscarEspecie("Eevee");
        assertThrows(FalhaGravacaoException.class,
                () -> controller.capturarPokemon(eevee, GeneroPokemon.FEMEA, "Luna"));

        assertEquals(1, controller.getTotalCapturados());
        assertTrue(controller.possuiEspecie(133));
    }
}
