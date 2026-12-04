package pokedex.ui;

import java.util.Locale;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import pokedex.controller.PokedexController;
import pokedex.exception.CapturaInvalidaException;
import pokedex.exception.FalhaGravacaoException;
import pokedex.exception.PokemonNaoEncontradoException;
import pokedex.model.GeneroPokemon;
import pokedex.model.PokemonConhecido;
import pokedex.model.PokemonDesconhecido;
import pokedex.model.TipoPokemon;

/**
 * Tela "Adicionar Novo Pokémon" (F07 a F10): permite buscar espécie por nome ou número,
 * pré-visualizar seus dados da Pokédex, informar gênero e apelido opcional, e confirmar ou cancelar a captura.
 */
public final class PainelAdicionarPokemon extends VBox {

    private final PokedexController controller;
    private final Runnable aoCapturar;

    private final TextField campoBusca;
    private final Label labelMensagem;

    private final VBox caixaPreview;
    private final Label labelPreviewTitulo;
    private final FlowPane badgesPreviewTipos;
    private final Label labelPreviewDetalhes;

    private final VBox caixaFormulario;
    private final ComboBox<GeneroPokemon> comboGenero;
    private final TextField campoApelido;

    private PokemonDesconhecido especieSelecionada;

    /**
     * Constrói o painel de adição/captura de Pokémon.
     *
     * @param controller Controlador principal da Pokédex.
     * @param aoCapturar Callback chamado após uma captura bem-sucedida para atualizar as demais abas.
     */
    public PainelAdicionarPokemon(PokedexController controller, Runnable aoCapturar) {
        this.controller = controller;
        this.aoCapturar = aoCapturar;

        setSpacing(12);
        setPadding(new Insets(8));

        // F07: Busca de espécie
        Label tituloBusca = new Label("Buscar Espécie no Catálogo (Nome ou Número de 1 a 151)");
        tituloBusca.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        campoBusca = new TextField();
        campoBusca.setPromptText("Ex.: Pikachu ou 25");
        campoBusca.setPrefWidth(260);
        campoBusca.setOnAction(e -> buscarEspecie());

        Button botaoBuscar = new Button("Buscar");
        botaoBuscar.getStyleClass().add("blue-btn");
        botaoBuscar.setOnAction(e -> buscarEspecie());

        HBox linhaBusca = new HBox(10, campoBusca, botaoBuscar);
        linhaBusca.setAlignment(Pos.CENTER_LEFT);

        labelMensagem = new Label();
        labelMensagem.setWrapText(true);

        VBox cardBusca = new VBox(8, tituloBusca, linhaBusca, labelMensagem);
        cardBusca.getStyleClass().add("filter-bar");

        // F08: Pré-visualização da espécie
        labelPreviewTitulo = new Label();
        labelPreviewTitulo.getStyleClass().add("lcd-dark-title");

        badgesPreviewTipos = new FlowPane(6, 4);

        labelPreviewDetalhes = new Label();
        labelPreviewDetalhes.getStyleClass().add("lcd-dark-text");
        labelPreviewDetalhes.setWrapText(true);

        caixaPreview = new VBox(10, labelPreviewTitulo, badgesPreviewTipos, labelPreviewDetalhes);
        caixaPreview.getStyleClass().add("lcd-dark");
        VBox.setVgrow(caixaPreview, Priority.NEVER);

        // F09 e F10: Formulário de captura e botão cancelar
        Label tituloFormulario = new Label("Dados da Captura");
        tituloFormulario.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        comboGenero = new ComboBox<>();
        comboGenero.setPrefWidth(220);

        campoApelido = new TextField();
        campoApelido.setPromptText("Opcional (máximo 12 caracteres)");
        campoApelido.setPrefWidth(220);

        GridPane grade = new GridPane();
        grade.setHgap(10);
        grade.setVgap(10);
        grade.add(new Label("Gênero:"), 0, 0);
        grade.add(comboGenero, 1, 0);
        grade.add(new Label("Apelido:"), 0, 1);
        grade.add(campoApelido, 1, 1);

        Button botaoConfirmar = new Button("Confirmar Captura");
        botaoConfirmar.getStyleClass().add("green-btn");
        botaoConfirmar.setOnAction(e -> confirmarCaptura());

        Button botaoCancelar = new Button("Cancelar");
        botaoCancelar.getStyleClass().add("secondary-btn");
        botaoCancelar.setOnAction(e -> cancelarCaptura());

        HBox botoesCaptura = new HBox(10, botaoConfirmar, botaoCancelar);
        botoesCaptura.setAlignment(Pos.CENTER_LEFT);

        caixaFormulario = new VBox(12, tituloFormulario, grade, botoesCaptura);
        caixaFormulario.getStyleClass().add("filter-bar");

        getChildren().addAll(cardBusca, caixaPreview, caixaFormulario);
        resetarParaEstadoInicial();
    }

    /**
     * Pré-seleciona diretamente uma espécie na tela de captura (usado pelo botão "Capturar" em F12).
     *
     * @param especie Espécie escolhida no catálogo.
     */
    public void selecionarEspecieParaCaptura(PokemonDesconhecido especie) {
        if (especie == null) {
            return;
        }
        campoBusca.setText(especie.getNome());
        limparMensagem();
        exibirPreview(especie);
    }

    private void buscarEspecie() {
        limparMensagem();
        try {
            PokemonDesconhecido encontrada = controller.buscarEspecie(campoBusca.getText());
            exibirPreview(encontrada);
        } catch (PokemonNaoEncontradoException e) {
            especieSelecionada = null;
            ocultarAreaCaptura();
            mostrarErro(e.getMessage());
        }
    }

    private void exibirPreview(PokemonDesconhecido especie) {
        this.especieSelecionada = especie;

        labelPreviewTitulo.setText(String.format("#%03d - %s", especie.getNumero(), especie.getNome()));
        badgesPreviewTipos.getChildren().clear();
        for (TipoPokemon tipo : especie.getTipos()) {
            Label badge = new Label(tipo.getNomeExibicao());
            badge.getStyleClass().add("type-badge");
            badge.setStyle("-fx-background-color: " + tipo.getCorHex() + ";");
            badgesPreviewTipos.getChildren().add(badge);
        }

        labelPreviewDetalhes.setText(String.format(Locale.US,
                "Ataque: %d   |   Defesa: %d%n"
                        + "Peso: %.1f kg   |   Altura: %.1f m%n"
                        + "Gêneros possíveis: %s%n%n"
                        + "Descrição da Pokédex:%n%s",
                especie.getAtaque(),
                especie.getDefesa(),
                especie.getPeso(),
                especie.getAltura(),
                especie.getGenerosPossiveisFormatados(),
                especie.getDescricao()));

        comboGenero.setItems(FXCollections.observableArrayList(especie.getGenerosPossiveis()));
        comboGenero.getSelectionModel().selectFirst();
        comboGenero.setDisable(especie.getGenerosPossiveis().size() <= 1);
        campoApelido.clear();

        caixaPreview.setVisible(true);
        caixaPreview.setManaged(true);
        caixaFormulario.setVisible(true);
        caixaFormulario.setManaged(true);
    }

    private void confirmarCaptura() {
        if (especieSelecionada == null) {
            mostrarErro("Busque uma espécie antes de confirmar a captura.");
            return;
        }

        limparMensagem();
        try {
            PokemonConhecido capturado = controller.capturarPokemon(
                    especieSelecionada,
                    comboGenero.getValue(),
                    campoApelido.getText());

            aoCapturar.run();
            resetarParaEstadoInicial();
            mostrarSucesso("Pokémon capturado e salvo na coleção: " + capturado);
        } catch (CapturaInvalidaException e) {
            mostrarErro(e.getMessage());
        } catch (FalhaGravacaoException e) {
            aoCapturar.run();
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Erro ao Salvar Coleção");
            alerta.setHeaderText("Pokémon adicionado à memória, mas houve falha ao gravar colecao.csv");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
            resetarParaEstadoInicial();
        }
    }

    private void cancelarCaptura() {
        resetarParaEstadoInicial();
        limparMensagem();
    }

    private void resetarParaEstadoInicial() {
        especieSelecionada = null;
        campoBusca.clear();
        campoApelido.clear();
        comboGenero.getItems().clear();
        ocultarAreaCaptura();
    }

    private void ocultarAreaCaptura() {
        caixaPreview.setVisible(false);
        caixaPreview.setManaged(false);
        caixaFormulario.setVisible(false);
        caixaFormulario.setManaged(false);
    }

    private void mostrarErro(String mensagem) {
        labelMensagem.getStyleClass().removeAll("error-label", "success-label");
        labelMensagem.getStyleClass().add("error-label");
        labelMensagem.setText(mensagem);
    }

    private void mostrarSucesso(String mensagem) {
        labelMensagem.getStyleClass().removeAll("error-label", "success-label");
        labelMensagem.getStyleClass().add("success-label");
        labelMensagem.setText(mensagem);
    }

    private void limparMensagem() {
        labelMensagem.setText("");
        labelMensagem.getStyleClass().removeAll("error-label", "success-label");
    }
}
