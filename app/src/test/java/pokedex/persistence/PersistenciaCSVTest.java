package pokedex.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import pokedex.exception.ArquivoInvalidoException;
import pokedex.exception.CapturaInvalidaException;
import pokedex.exception.FalhaGravacaoException;
import pokedex.exception.PokemonNaoEncontradoException;
import pokedex.model.Catalogo;
import pokedex.model.GeneroPokemon;
import pokedex.model.PokemonConhecido;

class PersistenciaCSVTest {

    private static Catalogo catalogo;

    @BeforeAll
    static void prepararCatalogo() throws ArquivoInvalidoException {
        catalogo = new Catalogo(new CatalogoRepositorioCSV().carregarCatalogoPadrao());
    }

    @Test
    void deveRejeitarCatalogoAusenteOuMalFormatado(@TempDir Path dirTemp) throws IOException {
        CatalogoRepositorioCSV repo = new CatalogoRepositorioCSV();

        assertThrows(ArquivoInvalidoException.class,
                () -> repo.carregar(dirTemp.resolve("inexistente.csv")));

        Path malFormatado = dirTemp.resolve("catalogo_ruim.csv");
        Files.writeString(malFormatado,
                "numero;nome;tipos;ataque;defesa;peso;altura;generos;descricao\n1;Bulbasaur;PLANTA\n",
                StandardCharsets.UTF_8);

        assertThrows(ArquivoInvalidoException.class, () -> repo.carregar(malFormatado));
    }

    @Test
    void deveRetornarListaVaziaNaPrimeiraExecucaoSemArquivo(@TempDir Path dirTemp) throws ArquivoInvalidoException {
        ColecaoRepositorioCSV repo = new ColecaoRepositorioCSV(catalogo);
        List<PokemonConhecido> carregados = repo.carregar(dirTemp.resolve("colecao.csv"));
        assertTrue(carregados.isEmpty());
    }

    @Test
    void deveSalvarECarregarColecaoPreservandoTodosOsCampos(@TempDir Path dirTemp)
            throws PokemonNaoEncontradoException, CapturaInvalidaException,
            FalhaGravacaoException, ArquivoInvalidoException {
        ColecaoRepositorioCSV repo = new ColecaoRepositorioCSV(catalogo);
        Path arquivo = dirTemp.resolve("colecao.csv");

        PokemonConhecido pikachu = new PokemonConhecido(
                "id-001", catalogo.buscarPorNumero(25), GeneroPokemon.MACHO, "Sparky", LocalDate.of(2026, 11, 20));
        PokemonConhecido mew = new PokemonConhecido(
                "id-002", catalogo.buscarPorNumero(151), GeneroPokemon.SEM_GENERO, "", LocalDate.of(2026, 11, 21));

        repo.salvar(arquivo, List.of(pikachu, mew));
        List<PokemonConhecido> lidos = repo.carregar(arquivo);

        assertEquals(2, lidos.size());
        assertEquals("id-001", lidos.get(0).getId());
        assertEquals(25, lidos.get(0).getNumero());
        assertEquals("Sparky", lidos.get(0).getApelido());
        assertEquals(GeneroPokemon.MACHO, lidos.get(0).getGenero());
        assertEquals(LocalDate.of(2026, 11, 20), lidos.get(0).getDataCaptura());

        assertEquals("id-002", lidos.get(1).getId());
        assertEquals(151, lidos.get(1).getNumero());
        assertEquals(GeneroPokemon.SEM_GENERO, lidos.get(1).getGenero());
        assertEquals("", lidos.get(1).getApelido());
    }

    @Test
    void deveLancarArquivoInvalidoSemApagarArquivoCorrompido(@TempDir Path dirTemp) throws IOException {
        ColecaoRepositorioCSV repo = new ColecaoRepositorioCSV(catalogo);
        Path corrompido = dirTemp.resolve("colecao.csv");
        String conteudoCorrompido = "id;numero;genero;apelido;dataCaptura\nid-1;999;MACHO;Bug;2026-11-20\n";
        Files.writeString(corrompido, conteudoCorrompido, StandardCharsets.UTF_8);

        assertThrows(ArquivoInvalidoException.class, () -> repo.carregar(corrompido));
        assertTrue(Files.exists(corrompido));
        assertEquals(conteudoCorrompido, Files.readString(corrompido, StandardCharsets.UTF_8));
    }

    @Test
    void deveLancarFalhaGravacaoQuandoDestinoEhDiretorio(@TempDir Path dirTemp) {
        ColecaoRepositorioCSV repo = new ColecaoRepositorioCSV(catalogo);
        assertThrows(FalhaGravacaoException.class, () -> repo.salvar(dirTemp, List.of()));
    }
}
