package pokedex.ui;

import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import pokedex.controller.PokedexController;
import pokedex.model.PokemonDesconhecido;
import pokedex.model.TipoPokemon;
import pokedex.strategy.EstrategiaOrdenacao;

/**
 * Tela "Pokémons Disponíveis" (F11 a F14): exibe o catálogo das 151 espécies de Kanto,
 * marca as já capturadas, permite filtrar, ordenar, inspecionar e iniciar a captura diretamente.
 */
public final class PainelPokemonsDisponiveis extends VBox {

    private final PokedexController controller;
    private final Consumer<PokemonDesconhecido> aoSolicitarCaptura;

    private final TextField campoBusca;
    private final ComboBox<TipoPokemon> comboTipo;
    private final ComboBox<String> comboSituacao;
    private final ComboBox<EstrategiaOrdenacao> comboOrdenacao;
    private final ComboBox<String> comboDirecao;

    private final TableView<PokemonDesconhecido> tabela;
    private final Button botaoCapturar;

    private final Label labelDetalheTitulo;
    private final FlowPane badgesTipos;
    private final Label labelDetalheCorpo;

    /**
     * Constrói o painel de Pokémons Disponíveis.
     *
     * @param controller         Controlador principal da Pokédex.
     * @param aoSolicitarCaptura Callback acionado pelo botão "Capturar" (F12 -> F08).
     */
    public PainelPokemonsDisponiveis(PokedexController controller,
                                     Consumer<PokemonDesconhecido> aoSolicitarCaptura) {
        this.controller = controller;
        this.aoSolicitarCaptura = aoSolicitarCaptura;

        setSpacing(10);
        setPadding(new Insets(4));

        // F13 e F14: Filtros e ordenação
        campoBusca = new TextField();
        campoBusca.setPromptText("Filtrar por nome...");
        campoBusca.setPrefWidth(180);

        comboTipo = new ComboBox<>();
        comboTipo.setPromptText("Todos os tipos");
        comboTipo.getItems().add(null);
        comboTipo.getItems().addAll(TipoPokemon.values());
        comboTipo.setButtonCell(criarCelulaOpcional("Todos os tipos"));
        comboTipo.setCellFactory(lv -> criarCelulaOpcional("Todos os tipos"));

        comboSituacao = new ComboBox<>(FXCollections.observableArrayList(
                "Todas as situações", "Capturado", "Não capturado"));
        comboSituacao.getSelectionModel().selectFirst();

        comboOrdenacao = new ComboBox<>();
        comboOrdenacao.getItems().addAll(controller.getEstrategiasDisponiveis());
        comboOrdenacao.getSelectionModel().selectFirst();

        comboDirecao = new ComboBox<>(FXCollections.observableArrayList("Crescente", "Decrescente"));
        comboDirecao.getSelectionModel().selectFirst();

        Button botaoLimpar = new Button("Limpar filtros");
        botaoLimpar.getStyleClass().add("secondary-btn");
        botaoLimpar.setOnAction(e -> limparFiltros());

        campoBusca.textProperty().addListener((obs, oldVal, newVal) -> atualizar());
        comboTipo.setOnAction(e -> atualizar());
        comboSituacao.setOnAction(e -> atualizar());
        comboOrdenacao.setOnAction(e -> atualizar());
        comboDirecao.setOnAction(e -> atualizar());

        HBox linhaFiltros = new HBox(8,
                new Label("Nome:"), campoBusca,
                new Label("Tipo:"), comboTipo,
                new Label("Situação:"), comboSituacao,
                botaoLimpar);
        linhaFiltros.setAlignment(Pos.CENTER_LEFT);

        HBox linhaOrdenacao = new HBox(8,
                new Label("Ordenar por:"), comboOrdenacao,
                new Label("Ordem:"), comboDirecao);
        linhaOrdenacao.setAlignment(Pos.CENTER_LEFT);

        VBox barraFiltros = new VBox(8, linhaFiltros, linhaOrdenacao);
        barraFiltros.getStyleClass().add("filter-bar");

        // F11: Tabela do catálogo
        tabela = criarTabela();
        VBox.setVgrow(tabela, Priority.ALWAYS);

        // F12: Detalhes da espécie e botão Capturar
        labelDetalheTitulo = new Label("Detalhes da Espécie");
        labelDetalheTitulo.getStyleClass().add("lcd-dark-title");
        labelDetalheTitulo.setWrapText(true);

        badgesTipos = new FlowPane(6, 4);

        labelDetalheCorpo = new Label("Selecione uma espécie da lista para ver seus atributos e descrição.");
        labelDetalheCorpo.getStyleClass().add("lcd-dark-text");
        labelDetalheCorpo.setWrapText(true);

        botaoCapturar = new Button("Capturar esta Espécie");
        botaoCapturar.getStyleClass().add("green-btn");
        botaoCapturar.setDisable(true);
        botaoCapturar.setMaxWidth(Double.MAX_VALUE);
        botaoCapturar.setOnAction(e -> {
            PokemonDesconhecido selecionada = tabela.getSelectionModel().getSelectedItem();
            if (selecionada != null) {
                aoSolicitarCaptura.accept(selecionada);
            }
        });

        VBox painelDetalhes = new VBox(12, labelDetalheTitulo, badgesTipos, labelDetalheCorpo, botaoCapturar);
        painelDetalhes.getStyleClass().add("lcd-dark");
        painelDetalhes.setPrefWidth(310);
        painelDetalhes.setMinWidth(280);

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, selecionada) -> {
            botaoCapturar.setDisable(selecionada == null);
            if (selecionada != null) {
                mostrarDetalhes(selecionada);
            } else {
                limparDetalhes();
            }
        });

        HBox.setHgrow(tabela, Priority.ALWAYS);
        HBox conteudo = new HBox(12, tabela, painelDetalhes);
        VBox.setVgrow(conteudo, Priority.ALWAYS);

        getChildren().addAll(barraFiltros, conteudo);
        atualizar();
    }

    private TableView<PokemonDesconhecido> criarTabela() {
        TableView<PokemonDesconhecido> tv = new TableView<>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<PokemonDesconhecido, String> colNumero = new TableColumn<>("Nº");
        colNumero.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("#%03d", c.getValue().getNumero())));
        colNumero.setMaxWidth(70);
        colNumero.setMinWidth(60);

        TableColumn<PokemonDesconhecido, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));

        TableColumn<PokemonDesconhecido, String> colTipos = new TableColumn<>("Tipo(s)");
        colTipos.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTiposFormatados()));

        TableColumn<PokemonDesconhecido, String> colSituacao = new TableColumn<>("Situação");
        colSituacao.setCellValueFactory(c -> {
            boolean capturado = controller.possuiEspecie(c.getValue().getNumero());
            return new SimpleStringProperty(capturado ? "✔ Capturado" : "Não capturado");
        });
        colSituacao.setMinWidth(115);

        tv.getColumns().setAll(List.of(colNumero, colNome, colTipos, colSituacao));
        return tv;
    }

    /**
     * Atualiza a listagem do catálogo mantendo seleção quando possível.
     */
    public void atualizar() {
        PokemonDesconhecido selecionadaAntes = tabela.getSelectionModel().getSelectedItem();

        Boolean apenasCapturados = null;
        if ("Capturado".equals(comboSituacao.getValue())) {
            apenasCapturados = Boolean.TRUE;
        } else if ("Não capturado".equals(comboSituacao.getValue())) {
            apenasCapturados = Boolean.FALSE;
        }

        boolean crescente = "Crescente".equals(comboDirecao.getValue());
        List<PokemonDesconhecido> lista = controller.listarCatalogo(
                comboTipo.getValue(),
                campoBusca.getText(),
                apenasCapturados,
                comboOrdenacao.getValue(),
                crescente);

        tabela.setItems(FXCollections.observableArrayList(lista));
        tabela.refresh();

        if (lista.isEmpty()) {
            tabela.setPlaceholder(new Label("Nenhum Pokémon encontrado"));
            limparDetalhes();
        } else if (selecionadaAntes != null && lista.contains(selecionadaAntes)) {
            tabela.getSelectionModel().select(selecionadaAntes);
            mostrarDetalhes(selecionadaAntes);
        } else {
            limparDetalhes();
        }
    }

    private void limparFiltros() {
        campoBusca.clear();
        comboTipo.setValue(null);
        comboSituacao.getSelectionModel().selectFirst();
        comboOrdenacao.getSelectionModel().selectFirst();
        comboDirecao.getSelectionModel().selectFirst();
        atualizar();
    }

    private void mostrarDetalhes(PokemonDesconhecido especie) {
        int exemplares = controller.contarPorEspecie(especie.getNumero());

        labelDetalheTitulo.setText(String.format("#%03d - %s", especie.getNumero(), especie.getNome()));
        badgesTipos.getChildren().clear();
        for (TipoPokemon tipo : especie.getTipos()) {
            Label badge = new Label(tipo.getNomeExibicao());
            badge.getStyleClass().add("type-badge");
            badge.setStyle("-fx-background-color: " + tipo.getCorHex() + ";");
            badgesTipos.getChildren().add(badge);
        }

        labelDetalheCorpo.setText(String.format(Locale.US,
                "Exemplares na coleção: %d%n"
                        + "Ataque: %d%n"
                        + "Defesa: %d%n"
                        + "Peso: %.1f kg%n"
                        + "Altura: %.1f m%n"
                        + "Gêneros possíveis: %s%n%n"
                        + "Descrição:%n%s",
                exemplares,
                especie.getAtaque(),
                especie.getDefesa(),
                especie.getPeso(),
                especie.getAltura(),
                especie.getGenerosPossiveisFormatados(),
                especie.getDescricao()));
    }

    private void limparDetalhes() {
        labelDetalheTitulo.setText("Detalhes da Espécie");
        badgesTipos.getChildren().clear();
        labelDetalheCorpo.setText("Selecione uma espécie da lista para ver seus atributos e descrição.");
    }

    private <T> ListCell<T> criarCelulaOpcional(String textoNulo) {
        return new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(textoNulo);
                } else {
                    setText(item.toString());
                }
            }
        };
    }
}
