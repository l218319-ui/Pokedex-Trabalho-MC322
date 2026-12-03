package pokedex.ui;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

import pokedex.persistence.CatalogoRepositorioCSV;

class MainTest {

    @Test
    void deveEncontrarRecursosEssenciaisDaAplicacao() {
        assertNotNull(Main.class.getResource("/css/pokedex.css"),
                "A folha de estilos pokedex.css deve estar presente em resources.");
        assertNotNull(CatalogoRepositorioCSV.class.getResource(CatalogoRepositorioCSV.RECURSO_PADRAO),
                "O arquivo catalogo_kanto.csv deve estar presente em resources.");
    }
}
