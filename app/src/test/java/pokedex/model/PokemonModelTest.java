package pokedex.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import pokedex.exception.CapturaInvalidaException;

class PokemonModelTest {

    private PokemonDesconhecido criarPikachu() {
        return new PokemonDesconhecido(
                25, "Pikachu", List.of(TipoPokemon.ELETRICO),
                55, 40, 6.0, 0.4,
                EnumSet.of(GeneroPokemon.MACHO, GeneroPokemon.FEMEA),
                "Pokémon rato elétrico.");
    }

    private PokemonDesconhecido criarTauros() {
        return new PokemonDesconhecido(
                128, "Tauros", List.of(TipoPokemon.NORMAL),
                100, 95, 88.4, 1.4,
                EnumSet.of(GeneroPokemon.MACHO),
                "Pokémon touro selvagem.");
    }

    @Test
    void deveConverterTiposEGenerosDeString() {
        assertEquals(TipoPokemon.AGUA, TipoPokemon.fromString("Água"));
        assertEquals(TipoPokemon.PLANTA, TipoPokemon.fromString("planta"));
        assertThrows(IllegalArgumentException.class, () -> TipoPokemon.fromString("Fada"));

        assertEquals(GeneroPokemon.FEMEA, GeneroPokemon.fromString("Fêmea"));
        assertEquals(GeneroPokemon.MACHO, GeneroPokemon.fromString("♂"));
        assertFalse(GeneroPokemon.SEM_GENERO.possuiGeneroDefinido());
        assertThrows(IllegalArgumentException.class, () -> GeneroPokemon.fromString("Desconhecido"));
    }

    @Test
    void deveValidarInvariantesDaClassePokemon() {
        assertThrows(IllegalArgumentException.class, () -> new PokemonDesconhecido(
                0, "Invalido", List.of(TipoPokemon.NORMAL), 10, 10, 1.0, 1.0,
                EnumSet.of(GeneroPokemon.MACHO), "desc"));

        assertThrows(IllegalArgumentException.class, () -> new PokemonDesconhecido(
                152, "Invalido", List.of(TipoPokemon.NORMAL), 10, 10, 1.0, 1.0,
                EnumSet.of(GeneroPokemon.MACHO), "desc"));

        assertThrows(IllegalArgumentException.class, () -> new PokemonDesconhecido(
                1, "Bulbasaur", List.of(TipoPokemon.PLANTA, TipoPokemon.VENENO, TipoPokemon.AGUA),
                49, 49, 6.9, 0.7, EnumSet.of(GeneroPokemon.MACHO), "desc"));
    }

    @Test
    void deveCriarPokemonDesconhecidoEFormatarDetalhes() {
        PokemonDesconhecido pikachu = criarPikachu();
        assertFalse(pikachu.isCapturado());
        assertTrue(pikachu.getDetalhesCompletos().contains("#025 - Pikachu"));
        assertTrue(pikachu.getDetalhesCompletos().contains("Elétrico"));
    }

    @Test
    void deveCriarPokemonConhecidoValidoEDistinguirExemplaresPorId() throws CapturaInvalidaException {
        PokemonDesconhecido pikachu = criarPikachu();
        PokemonConhecido p1 = new PokemonConhecido(pikachu, GeneroPokemon.MACHO, "Sparky");
        PokemonConhecido p2 = new PokemonConhecido(pikachu, GeneroPokemon.FEMEA, "");

        assertTrue(p1.isCapturado());
        assertTrue(p1.possuiApelido());
        assertEquals("Sparky", p1.getApelido());
        assertFalse(p2.possuiApelido());
        assertEquals("—", p2.getApelidoExibicao());
        assertNotEquals(p1, p2);
        assertTrue(p1.getDetalhesCompletos().contains("Sparky"));
        assertTrue(p1.getDetalhesCompletos().contains(p1.getDataCapturaFormatada()));
    }

    @Test
    void deveLancarCapturaInvalidaParaApelidoLongoOuGeneroIncompativel() {
        PokemonDesconhecido tauros = criarTauros();

        assertThrows(CapturaInvalidaException.class,
                () -> new PokemonConhecido(tauros, GeneroPokemon.FEMEA, "Touro"));

        assertThrows(CapturaInvalidaException.class,
                () -> new PokemonConhecido(tauros, GeneroPokemon.MACHO, "ApelidoMuitoLongo123"));

        assertThrows(CapturaInvalidaException.class,
                () -> new PokemonConhecido(tauros, GeneroPokemon.MACHO, "Nome;Invalido"));

        assertThrows(CapturaInvalidaException.class,
                () -> new PokemonConhecido("id-1", tauros, GeneroPokemon.MACHO, "Ok", null));
    }

    @Test
    void deveFormatarDataDeCapturaNoPadraoBrasileiro() throws CapturaInvalidaException {
        PokemonConhecido capturado = new PokemonConhecido(
                "id-fixo", criarPikachu(), GeneroPokemon.MACHO, "Raio", LocalDate.of(2026, 11, 30));
        assertEquals("30/11/2026", capturado.getDataCapturaFormatada());
    }
}
