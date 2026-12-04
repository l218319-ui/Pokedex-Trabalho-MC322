package pokedex.ui;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import pokedex.controller.PokedexController;
import pokedex.exception.FalhaGravacaoException;
import pokedex.model.GeneroPokemon;
import pokedex.model.PokemonConhecido;
import pokedex.model.TipoPokemon;
import pokedex.strategy.EstrategiaOrdenacao;

/**
 * Tela "Minha Coleção" (F01 a F06): lista os Pokémon capturados, exibe resumo de progresso
 * e quantidade por tipo, permite filtrar, ordenar, inspecionar detalhes e libertar Pokémon.
 */
public final class PainelMinhaColecao extends VBox {

    private final PokedexController controller;
    private final Runnable aoIrParaAdicionar;
    private final Runnable aoAlterarColecao;

    private final Label labelProgresso;
    private final ProgressBar barraProgresso;
    private final FlowPane painelResumoTipos;

    private final TextField campoBusca;
    private final ComboBox<TipoPokemon> comboTipo;
    private final ComboBox<GeneroPokemon> comboGenero;
    private final ComboBox<EstrategiaOrdenacao> comboOrdenacao;
    private final ComboBox<String> comboDirecao;

    private final TableView<PokemonConhecido> tabela;
    private final Button botaoInspecionar;
    private final Button botaoLibertar;

    private final VBox painelDetalhes;
    private final Label labelDetalheTitulo;
    private final FlowPane badgesTipos;
    private final Label labelDetalheCorpo;

    /**
     * Constrói o painel da aba Minha Coleção.
     *
     * @param controller       Controlador principal da Pokédex.
     * @param aoIrParaAdicionar Ação executada quando o usuário clica no atalho para F07 (coleção vazia).
     * @param aoAlterarColecao  Ação executada após libertar um Pokémon para sincronizar outras telas.
     */
    public PainelMinhaColecao(PokedexController controller,
                              Runnable aoIrParaAdicionar,
                              Runnable aoAlterarColecao) {
        this.controller = controller;
        this.aoIrParaAdicionar = aoIrParaAdicionar;
        this.aoAlterarColecao = aoAlterarColecao;

        setSpacing(10);
        setPadding(new Insets(4));

        // F06: Resumo da coleção
        labelProgresso = new Label();
        labelProgresso.getStyleClass().add("summary-title");

        barraProgresso = new ProgressBar(0);
        barraProgresso.setPrefWidth(220);

        painelResumoTipos = new FlowPane(6, 4);

        HBox linhaProgresso = new HBox(12, labelProgresso, barraProgresso);
        linhaProgresso.setAlignment(Pos.CENTER_LEFT);

        VBox caixaResumo = new VBox(6, linhaProgresso, painelResumoTipos);
        caixaResumo.getStyleClass().add("summary-box");

        // F03 e F04: Filtros e ordenação
        campoBusca = new TextField();
        campoBusca.setPromptText("Filtrar por nome ou apelido...");
        campoBusca.setPrefWidth(190);

        comboTipo = new ComboBox<>();
        comboTipo.setPromptText("Todos os tipos");
        comboTipo.getItems().add(null);
        comboTipo.getItems().addAll(TipoPokemon.values());
        comboTipo.setButtonCell(criarCelulaOpcional("Todos os tipos"));
        comboTipo.setCellFactory(lv -> criarCelulaOpcional("Todos os tipos"));

        comboGenero = new ComboBox<>();
        comboGenero.setPromptText("Todos os gêneros");
        comboGenero.getItems().add(null);
        comboGenero.getItems().addAll(GeneroPokemon.values());
        comboGenero.setButtonCell(criarCelulaOpcional("Todos os gêneros"));
        comboGenero.setCellFactory(lv -> criarCelulaOpcional("Todos os gêneros"));

        comboOrdenacao = new ComboBox<>();
        comboOrdenacao.getItems().addAll(controller.getEstrategiasDisponiveis());
        comboOrdenacao.getSelectionModel().selectFirst();

        comboDirecao = new ComboBox<>(FXCollections.observableArrayList("Crescente", "Decrescente"));
        comboDirecao.getSelectionModel().selectFirst();

        Button botaoLimpar = new Button("Limpar filtros");
        botaoLimpar.getStyleClass().add("secondary-btn");
        botaoLimpar.setOnAction(e -> limparFiltros());

        campoBusca.textProperty().addListener((obs, oldVal, newVal) -> atualizarTabela());
        comboTipo.setOnAction(e -> atualizarTabela());
        comboGenero.setOnAction(e -> atualizarTabela());
        comboOrdenacao.setOnAction(e -> atualizarTabela());
        comboDirecao.setOnAction(e -> atualizarTabela());

        HBox linhaFiltros = new HBox(8,
                new Label("Busca:"), campoBusca,
                new Label("Tipo:"), comboTipo,
                new Label("Gênero:"), comboGenero,
                botaoLimpar);
        linhaFiltros.setAlignment(Pos.CENTER_LEFT);

        HBox linhaOrdenacao = new HBox(8,
                new Label("Ordenar por:"), comboOrdenacao,
                new Label("Ordem:"), comboDirecao);
        linhaOrdenacao.setAlignment(Pos.CENTER_LEFT);

        VBox barraFiltros = new VBox(8, linhaFiltros, linhaOrdenacao);
        barraFiltros.getStyleClass().add("filter-bar");

        // F01: Tabela da coleção
        tabela = criarTabela();
        VBox.setVgrow(tabela, Priority.ALWAYS);

        // F02 e F05: Botões de ação
        botaoInspecionar = new Button("Inspecionar Pokémon");
        botaoInspecionar.getStyleClass().add("blue-btn");
        botaoInspecionar.setDisable(true);
        botaoInspecionar.setOnAction(e -> exibirDetalhesSelecionado());

        botaoLibertar = new Button("Libertar Pokémon");
        botaoLibertar.getStyleClass().add("danger-btn");
        botaoLibertar.setDisable(true);
        botaoLibertar.setOnAction(e -> confirmarELibertar());

        HBox barraAcoes = new HBox(10, botaoInspecionar, botaoLibertar);
        barraAcoes.setAlignment(Pos.CENTER_LEFT);

        VBox colunaEsquerda = new VBox(8, tabela, barraAcoes);
        HBox.setHgrow(colunaEsquerda, Priority.ALWAYS);

        // F02: Painel lateral de detalhes
        labelDetalheTitulo = new Label("Selecione um Pokémon");
        labelDetalheTitulo.getStyleClass().add("lcd-dark-title");
        labelDetalheTitulo.setWrapText(true);

        badgesTipos = new FlowPane(6, 4);

        labelDetalheCorpo = new Label("Escolha um Pokémon na lista e clique em \"Inspecionar Pokémon\" para ver todos os detalhes.");
        labelDetalheCorpo.getStyleClass().add("lcd-dark-text");
        labelDetalheCorpo.setWrapText(true);

        painelDetalhes = new VBox(10, labelDetalheTitulo, badgesTipos, labelDetalheCorpo);
        painelDetalhes.getStyleClass().add("lcd-dark");
        painelDetalhes.setPrefWidth(310);
        painelDetalhes.setMinWidth(280);

        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antigo, selecionado) -> {
            boolean semSelecao = (selecionado == null);
            botaoInspecionar.setDisable(semSelecao);
            botaoLibertar.setDisable(semSelecao);
            if (selecionado != null) {
                mostrarDetalhes(selecionado);
            } else {
                limparDetalhes();
            }
        });

        HBox conteudoPrincipal = new HBox(12, colunaEsquerda, painelDetalhes);
        VBox.setVgrow(conteudoPrincipal, Priority.ALWAYS);

        getChildren().addAll(caixaResumo, barraFiltros, conteudoPrincipal);
        atualizar();
    }

    private TableView<PokemonConhecido> criarTabela() {
        TableView<PokemonConhecido> tv = new TableView<>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<PokemonConhecido, String> colNumero = new TableColumn<>("Nº");
        colNumero.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("#%03d", c.getValue().getNumero())));
        colNumero.setMaxWidth(70);
        colNumero.setMinWidth(60);

        TableColumn<PokemonConhecido, String> colNome = new TableColumn<>("Nome");
        colNome.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNome()));

        TableColumn<PokemonConhecido, String> colApelido = new TableColumn<>("Apelido");
        colApelido.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getApelidoExibicao()));

        TableColumn<PokemonConhecido, String> colTipos = new TableColumn<>("Tipo(s)");
        colTipos.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTiposFormatados()));

        TableColumn<PokemonConhecido, String> colGenero = new TableColumn<>("Gênero");
        colGenero.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGenero().toString()));

        tv.getColumns().setAll(List.of(colNumero, colNome, colApelido, colTipos, colGenero));
        return tv;
    }

    /**
     * Atualiza o resumo (F06) e a tabela filtrada/ordenada (F01, F03, F04).
     */
    public void atualizar() {
        atualizarResumo();
        atualizarTabela();
    }

    private void atualizarResumo() {
        int especiesCapturadas = controller.getTotalEspeciesCapturadas();
        int totalEspecies = controller.getTotalEspecies();
        int totalExemplares = controller.getTotalCapturados();

        labelProgresso.setText(String.format(
                "Progresso da Pokédex: %d / %d espécies (%d exemplares no total)",
                especiesCapturadas, totalEspecies, totalExemplares));
        barraProgresso.setProgress((double) especiesCapturadas / totalEspecies);

        painelResumoTipos.getChildren().clear();
        Map<TipoPokemon, Integer> porTipo = controller.contarPorTipo();
        if (porTipo.isEmpty()) {
            Label vazio = new Label("Nenhum tipo registrado ainda.");
            vazio.getStyleClass().add("summary-detail");
            painelResumoTipos.getChildren().add(vazio);
        } else {
            for (Map.Entry<TipoPokemon, Integer> entrada : porTipo.entrySet()) {
                Label badge = criarBadgeTipo(entrada.getKey(),
                        entrada.getKey().getNomeExibicao() + ": " + entrada.getValue());
                painelResumoTipos.getChildren().add(badge);
            }
        }
    }

    private void atualizarTabela() {
        PokemonConhecido selecionadoAntes = tabela.getSelectionModel().getSelectedItem();

        if (controller.isColecaoVazia()) {
            tabela.setItems(FXCollections.observableArrayList());
            tabela.setPlaceholder(criarPlaceholderColecaoVazia());
            limparDetalhes();
            return;
        }

        boolean crescente = "Crescente".equals(comboDirecao.getValue());
        List<PokemonConhecido> lista = controller.listarColecao(
                comboTipo.getValue(),
                comboGenero.getValue(),
                campoBusca.getText(),
                comboOrdenacao.getValue(),
                crescente);

        tabela.setItems(FXCollections.observableArrayList(lista));
        if (lista.isEmpty()) {
            Label semResultados = new Label("Nenhum Pokémon encontrado");
            tabela.setPlaceholder(semResultados);
            limparDetalhes();
        } else if (selecionadoAntes != null && lista.contains(selecionadoAntes)) {
            tabela.getSelectionModel().select(selecionadoAntes);
        } else {
            limparDetalhes();
        }
    }

    private VBox criarPlaceholderColecaoVazia() {
        Label aviso = new Label("Sua coleção ainda está vazia! Capture seu primeiro Pokémon.");
        Button botaoAtalho = new Button("Adicionar Novo Pokémon");
        botaoAtalho.getStyleClass().add("blue-btn");
        botaoAtalho.setOnAction(e -> aoIrParaAdicionar.run());

        VBox caixa = new VBox(10, aviso, botaoAtalho);
        caixa.setAlignment(Pos.CENTER);
        return caixa;
    }

    private void limparFiltros() {
        campoBusca.clear();
        comboTipo.setValue(null);
        comboGenero.setValue(null);
        comboOrdenacao.getSelectionModel().selectFirst();
        comboDirecao.getSelectionModel().selectFirst();
        atualizarTabela();
    }

    private void exibirDetalhesSelecionado() {
        PokemonConhecido selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado != null) {
            mostrarDetalhes(selecionado);
        }
    }

    private void mostrarDetalhes(PokemonConhecido pokemon) {
        labelDetalheTitulo.setText(String.format("#%03d - %s", pokemon.getNumero(), pokemon.getNome()));
        badgesTipos.getChildren().clear();
        for (TipoPokemon tipo : pokemon.getTipos()) {
            badgesTipos.getChildren().add(criarBadgeTipo(tipo, tipo.getNomeExibicao()));
        }

        labelDetalheCorpo.setText(String.format(Locale.US,
                "Apelido: %s%n"
                        + "Gênero: %s%n"
                        + "Ataque: %d%n"
                        + "Defesa: %d%n"
                        + "Peso: %.1f kg%n"
                        + "Altura: %.1f m%n"
                        + "Data da captura: %s%n%n"
                        + "Descrição:%n%s",
                pokemon.getApelidoExibicao(),
                pokemon.getGenero().toString(),
                pokemon.getAtaque(),
                pokemon.getDefesa(),
                pokemon.getPeso(),
                pokemon.getAltura(),
                pokemon.getDataCapturaFormatada(),
                pokemon.getDescricao()));
    }

    private void limparDetalhes() {
        labelDetalheTitulo.setText("Detalhes do Pokémon");
        badgesTipos.getChildren().clear();
        labelDetalheCorpo.setText("Selecione um Pokémon da sua coleção para inspecionar seus atributos.");
    }

    private void confirmarELibertar() {
        PokemonConhecido selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Libertar Pokémon");
        confirmacao.setHeaderText("Deseja libertar " + selecionado + "?");
        confirmacao.setContentText("Esta ação removerá o Pokémon permanentemente da sua coleção.");

        Optional<ButtonType> resposta = confirmacao.showAndWait();
        if (resposta.isEmpty() || resposta.get() != ButtonType.OK) {
            return;
        }

        try {
            controller.libertarPokemon(selecionado);
        } catch (FalhaGravacaoException e) {
            Alert erro = new Alert(Alert.AlertType.ERROR);
            erro.setTitle("Erro ao Salvar");
            erro.setHeaderText("Não foi possível atualizar o arquivo colecao.csv");
            erro.setContentText(e.getMessage() + "\nA alteração foi mantida na memória.");
            erro.showAndWait();
        }
        atualizar();
        aoAlterarColecao.run();
    }

    private Label criarBadgeTipo(TipoPokemon tipo, String texto) {
        Label badge = new Label(texto);
        badge.getStyleClass().add("type-badge");
        badge.setStyle("-fx-background-color: " + tipo.getCorHex() + ";");
        return badge;
    }

    private <T> javafx.scene.control.ListCell<T> criarCelulaOpcional(String textoNulo) {
        return new javafx.scene.control.ListCell<>() {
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
