package pokedex.ui;

import java.net.URL;
import java.nio.file.Path;
import java.util.Optional;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import pokedex.controller.PokedexController;
import pokedex.exception.ArquivoInvalidoException;
import pokedex.exception.FalhaGravacaoException;
import pokedex.model.Catalogo;
import pokedex.model.Colecao;
import pokedex.model.PokemonDesconhecido;
import pokedex.persistence.ColecaoRepositorioCSV;

/**
 * Classe principal da interface gráfica JavaFX da Pokédex de Kanto.
 * Gerencia o ciclo de vida (F15 a F18) e a navegação entre os 4 menus da proposta.
 */
public class Main extends Application {

    private PokedexController controller;
    private StackPane areaConteudo;

    private PainelMinhaColecao painelMinhaColecao;
    private PainelAdicionarPokemon painelAdicionarPokemon;
    private PainelPokemonsDisponiveis painelPokemonsDisponiveis;

    private Button btnMinhaColecao;
    private Button btnAdicionar;
    private Button btnDisponiveis;

    @Override
    public void start(Stage stage) {
        Path caminhoColecao = Path.of(ColecaoRepositorioCSV.ARQUIVO_PADRAO);

        // F15: Carregar catálogo ao iniciar
        Catalogo catalogo;
        try {
            catalogo = PokedexController.carregarCatalogoPadrao();
        } catch (ArquivoInvalidoException e) {
            mostrarAlerta(Alert.AlertType.ERROR,
                    "Erro Crítico ao Carregar Catálogo",
                    "Não foi possível iniciar a Pokédex.",
                    e.getMessage());
            Platform.exit();
            return;
        }

        // F16: Carregar coleção logo após F15
        Colecao colecao;
        try {
            colecao = PokedexController.carregarColecao(catalogo, caminhoColecao);
        } catch (ArquivoInvalidoException e) {
            mostrarAlerta(Alert.AlertType.WARNING,
                    "Coleção Corrompida",
                    "O arquivo colecao.csv não pôde ser lido corretamente.",
                    e.getMessage() + "\n\nO programa iniciará com uma coleção vazia. "
                            + "O arquivo antigo não foi apagado e só será substituído na próxima gravação.");
            colecao = new Colecao();
        }

        controller = new PokedexController(
                catalogo,
                colecao,
                new ColecaoRepositorioCSV(catalogo),
                caminhoColecao);

        BorderPane raiz = construirLayout(stage);
        Scene cena = new Scene(raiz, 1080, 720);

        URL css = Main.class.getResource("/css/pokedex.css");
        if (css != null) {
            cena.getStylesheets().add(css.toExternalForm());
        }

        stage.setTitle("Pokédex Kanto 1997 — MC322");
        stage.setMinWidth(940);
        stage.setMinHeight(620);
        stage.setScene(cena);

        // F18: Interceptar fechamento da janela para salvar a coleção
        stage.setOnCloseRequest(evento -> {
            evento.consume();
            encerrarAplicacao(stage);
        });

        stage.show();
    }

    private BorderPane construirLayout(Stage stage) {
        BorderPane shell = new BorderPane();
        shell.getStyleClass().add("pokedex-shell");

        // Painéis funcionais
        painelMinhaColecao = new PainelMinhaColecao(
                controller,
                this::abrirAbaAdicionar,
                this::sincronizarTelas);

        painelAdicionarPokemon = new PainelAdicionarPokemon(
                controller,
                this::sincronizarTelas);

        painelPokemonsDisponiveis = new PainelPokemonsDisponiveis(
                controller,
                this::abrirCapturaParaEspecie);

        // Topo estilo Pokédex 1997 (lente azul + 3 LEDs + título + 4 botões de menu)
        VBox topo = new VBox(12, criarCabecalhoPokedex(), criarBarraMenu(stage));
        BorderPane.setMargin(topo, new Insets(0, 0, 12, 0));
        shell.setTop(topo);

        // Área central (moldura da tela)
        areaConteudo = new StackPane();
        areaConteudo.getStyleClass().add("screen-bezel");
        shell.setCenter(areaConteudo);

        abrirAbaMinhaColecao();
        return shell;
    }

    private HBox criarCabecalhoPokedex() {
        Circle lenteExterna = new Circle(22);
        lenteExterna.getStyleClass().add("lens-outer");
        Circle lenteInterna = new Circle(18);
        lenteInterna.getStyleClass().add("lens-inner");
        StackPane lente = new StackPane(lenteExterna, lenteInterna);

        Circle ledVermelho = new Circle(6);
        ledVermelho.getStyleClass().add("led-red");
        Circle ledAmarelo = new Circle(6);
        ledAmarelo.getStyleClass().add("led-yellow");
        Circle ledVerde = new Circle(6);
        ledVerde.getStyleClass().add("led-green");
        HBox leds = new HBox(6, ledVermelho, ledAmarelo, ledVerde);
        leds.setAlignment(Pos.TOP_LEFT);

        Label titulo = new Label("POKÉDEX KANTO");
        titulo.getStyleClass().add("pokedex-title");
        Label subtitulo = new Label("Enciclopédia Interativa — 1ª Geração (151 Espécies)");
        subtitulo.getStyleClass().add("pokedex-subtitle");
        VBox textos = new VBox(2, titulo, subtitulo);

        Region espacador = new Region();
        HBox.setHgrow(espacador, Priority.ALWAYS);

        HBox cabecalho = new HBox(14, lente, leds, textos, espacador);
        cabecalho.setAlignment(Pos.CENTER_LEFT);
        cabecalho.getStyleClass().add("pokedex-header");
        return cabecalho;
    }

    private HBox criarBarraMenu(Stage stage) {
        btnMinhaColecao = new Button("1. Minha Coleção");
        btnMinhaColecao.getStyleClass().add("menu-btn");
        btnMinhaColecao.setOnAction(e -> abrirAbaMinhaColecao());

        btnAdicionar = new Button("2. Adicionar Novo Pokémon");
        btnAdicionar.getStyleClass().add("menu-btn");
        btnAdicionar.setOnAction(e -> abrirAbaAdicionar());

        btnDisponiveis = new Button("3. Pokémons Disponíveis");
        btnDisponiveis.getStyleClass().add("menu-btn");
        btnDisponiveis.setOnAction(e -> abrirAbaDisponiveis());

        Region espacador = new Region();
        HBox.setHgrow(espacador, Priority.ALWAYS);

        Button btnSair = new Button("4. Sair");
        btnSair.getStyleClass().addAll("menu-btn", "menu-btn-exit");
        btnSair.setOnAction(e -> encerrarAplicacao(stage));

        HBox barra = new HBox(10, btnMinhaColecao, btnAdicionar, btnDisponiveis, espacador, btnSair);
        barra.setAlignment(Pos.CENTER_LEFT);
        return barra;
    }

    private void abrirAbaMinhaColecao() {
        painelMinhaColecao.atualizar();
        definirTelaAtiva(painelMinhaColecao, btnMinhaColecao);
    }

    private void abrirAbaAdicionar() {
        definirTelaAtiva(painelAdicionarPokemon, btnAdicionar);
    }

    private void abrirAbaDisponiveis() {
        painelPokemonsDisponiveis.atualizar();
        definirTelaAtiva(painelPokemonsDisponiveis, btnDisponiveis);
    }

    private void abrirCapturaParaEspecie(PokemonDesconhecido especie) {
        painelAdicionarPokemon.selecionarEspecieParaCaptura(especie);
        definirTelaAtiva(painelAdicionarPokemon, btnAdicionar);
    }

    private void sincronizarTelas() {
        painelMinhaColecao.atualizar();
        painelPokemonsDisponiveis.atualizar();
    }

    private void definirTelaAtiva(Node painel, Button botaoAtivo) {
        areaConteudo.getChildren().setAll(painel);
        btnMinhaColecao.getStyleClass().remove("menu-btn-active");
        btnAdicionar.getStyleClass().remove("menu-btn-active");
        btnDisponiveis.getStyleClass().remove("menu-btn-active");
        botaoAtivo.getStyleClass().add("menu-btn-active");
    }

    /**
     * Salva a coleção e encerra a aplicação (F18).
     * Se a gravação falhar, pergunta ao usuário se deseja sair mesmo assim.
     */
    private void encerrarAplicacao(Stage stage) {
        try {
            controller.salvarColecao();
            stage.close();
            Platform.exit();
        } catch (FalhaGravacaoException e) {
            Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
            alerta.setTitle("Erro ao Salvar ao Sair");
            alerta.setHeaderText("Não foi possível gravar colecao.csv.");
            alerta.setContentText(e.getMessage() + "\n\nDeseja sair mesmo assim e perder alterações não salvas?");

            Optional<ButtonType> resposta = alerta.showAndWait();
            if (resposta.isPresent() && resposta.get() == ButtonType.OK) {
                stage.close();
                Platform.exit();
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String cabecalho, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecalho);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
