package pokedex.controller;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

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
import pokedex.persistence.CatalogoRepositorioCSV;
import pokedex.persistence.ColecaoRepositorioCSV;
import pokedex.strategy.EstrategiaOrdenacao;
import pokedex.strategy.OrdenacaoPorAltura;
import pokedex.strategy.OrdenacaoPorAtaque;
import pokedex.strategy.OrdenacaoPorDefesa;
import pokedex.strategy.OrdenacaoPorNome;
import pokedex.strategy.OrdenacaoPorNumero;
import pokedex.strategy.OrdenacaoPorPeso;

/**
 * Controlador principal da Pokédex, responsável por coordenar o {@link Catalogo},
 * a {@link Colecao}, as estratégias de ordenação e a persistência em arquivos CSV.
 */
public class PokedexController {

    private final Catalogo catalogo;
    private final Colecao colecao;
    private final ColecaoRepositorioCSV colecaoRepositorio;
    private final Path caminhoColecao;
    private final List<EstrategiaOrdenacao> estrategiasDisponiveis;

    /**
     * Cria o controlador com todas as dependências explicitamente informadas.
     *
     * @param catalogo           Catálogo oficial de espécies.
     * @param colecao            Coleção pessoal de Pokémon capturados.
     * @param colecaoRepositorio Repositório responsável por salvar/ler a coleção.
     * @param caminhoColecao     Caminho do arquivo {@code colecao.csv}.
     */
    public PokedexController(Catalogo catalogo, Colecao colecao,
                             ColecaoRepositorioCSV colecaoRepositorio, Path caminhoColecao) {
        if (catalogo == null) {
            throw new IllegalArgumentException("O catálogo não pode ser nulo.");
        }
        if (colecao == null) {
            throw new IllegalArgumentException("A coleção não pode ser nula.");
        }
        if (colecaoRepositorio == null) {
            throw new IllegalArgumentException("O repositório da coleção não pode ser nulo.");
        }
        if (caminhoColecao == null) {
            throw new IllegalArgumentException("O caminho da coleção não pode ser nulo.");
        }

        this.catalogo = catalogo;
        this.colecao = colecao;
        this.colecaoRepositorio = colecaoRepositorio;
        this.caminhoColecao = caminhoColecao;
        this.estrategiasDisponiveis = List.of(
                new OrdenacaoPorNumero(),
                new OrdenacaoPorNome(),
                new OrdenacaoPorAtaque(),
                new OrdenacaoPorDefesa(),
                new OrdenacaoPorPeso(),
                new OrdenacaoPorAltura()
        );
    }

    /**
     * Carrega o catálogo padrão das 151 espécies de Kanto (F15).
     *
     * @return Instância de {@link Catalogo} preenchida.
     * @throws ArquivoInvalidoException Se o arquivo do catálogo estiver ausente ou corrompido.
     */
    public static Catalogo carregarCatalogoPadrao() throws ArquivoInvalidoException {
        CatalogoRepositorioCSV repositorio = new CatalogoRepositorioCSV();
        return new Catalogo(repositorio.carregarCatalogoPadrao());
    }

    /**
     * Tenta carregar a coleção salva em disco (F16).
     * Se o arquivo não existir, retorna uma coleção vazia.
     *
     * @param catalogo       Catálogo de espécies já carregado.
     * @param caminhoColecao Caminho para {@code colecao.csv}.
     * @return Coleção reconstruída.
     * @throws ArquivoInvalidoException Se o arquivo existir mas estiver corrompido ou com espécie inválida.
     */
    public static Colecao carregarColecao(Catalogo catalogo, Path caminhoColecao)
            throws ArquivoInvalidoException {
        ColecaoRepositorioCSV repositorio = new ColecaoRepositorioCSV(catalogo);
        return new Colecao(repositorio.carregar(caminhoColecao));
    }

    /**
     * Busca uma espécie no catálogo por nome (sem diferenciar maiúsculas) ou número de 1 a 151 (F07).
     *
     * @param entrada Nome ou número informado pelo usuário.
     * @return Espécie localizada.
     * @throws PokemonNaoEncontradoException Se o campo estiver vazio ou a espécie não existir.
     */
    public PokemonDesconhecido buscarEspecie(String entrada) throws PokemonNaoEncontradoException {
        return catalogo.buscarPorTexto(entrada);
    }

    /**
     * Registra a captura de um novo Pokémon, adiciona-o à coleção e salva o arquivo (F09 e F17).
     * Caso ocorra erro na gravação, o Pokémon permanece salvo em memória.
     *
     * @param especie Espécie capturada.
     * @param genero  Gênero selecionado.
     * @param apelido Apelido opcional (até 12 caracteres).
     * @return Exemplar capturado recém-criado.
     * @throws CapturaInvalidaException Se gênero ou apelido forem inválidos.
     * @throws FalhaGravacaoException   Se ocorrer falha ao gravar {@code colecao.csv}.
     */
    public PokemonConhecido capturarPokemon(PokemonDesconhecido especie, GeneroPokemon genero, String apelido)
            throws CapturaInvalidaException, FalhaGravacaoException {
        PokemonConhecido novoPokemon = new PokemonConhecido(especie, genero, apelido);
        colecao.adicionar(novoPokemon);
        salvarColecao();
        return novoPokemon;
    }

    /**
     * Remove (liberta) um Pokémon da coleção e grava a atualização em arquivo (F05 e F17).
     *
     * @param pokemon Exemplar a ser libertado.
     * @return {@code true} se foi removido; {@code false} caso contrário.
     * @throws FalhaGravacaoException Se ocorrer falha ao gravar {@code colecao.csv}.
     */
    public boolean libertarPokemon(PokemonConhecido pokemon) throws FalhaGravacaoException {
        boolean removido = colecao.remover(pokemon);
        if (removido) {
            salvarColecao();
        }
        return removido;
    }

    /**
     * Salva toda a coleção atual em {@code colecao.csv} (F17 e F18).
     *
     * @throws FalhaGravacaoException Se não for possível gravar o arquivo.
     */
    public void salvarColecao() throws FalhaGravacaoException {
        colecaoRepositorio.salvar(caminhoColecao, colecao.listarTodos());
    }

    /**
     * Retorna os Pokémon da coleção aplicando filtros combinados (F04) e ordenação (F03),
     * sem alterar a ordem original da coleção salva.
     *
     * @param tipo       Tipo para filtrar (ou {@code null}).
     * @param genero     Gênero para filtrar (ou {@code null}).
     * @param trechoNome Trecho do nome ou apelido (ou {@code null}/vazio).
     * @param estrategia Estratégia de ordenação (se {@code null}, usa ordenação por número).
     * @param crescente  {@code true} para crescente; {@code false} para decrescente.
     * @return Lista filtrada e ordenada para exibição.
     */
    public List<PokemonConhecido> listarColecao(TipoPokemon tipo, GeneroPokemon genero, String trechoNome,
                                                EstrategiaOrdenacao estrategia, boolean crescente) {
        List<PokemonConhecido> filtrados = colecao.filtrar(tipo, genero, trechoNome);
        EstrategiaOrdenacao ativa = (estrategia != null) ? estrategia : estrategiasDisponiveis.get(0);
        return ativa.ordenar(filtrados, crescente);
    }

    /**
     * Retorna as espécies do catálogo aplicando filtros combinados (F14) e ordenação (F13).
     *
     * @param tipo             Tipo para filtrar (ou {@code null}).
     * @param trechoNome       Trecho do nome (ou {@code null}/vazio).
     * @param apenasCapturados {@code true} (capturados), {@code false} (não capturados) ou {@code null} (todos).
     * @param estrategia       Estratégia de ordenação (se {@code null}, usa ordenação por número).
     * @param crescente        {@code true} para crescente; {@code false} para decrescente.
     * @return Lista filtrada e ordenada de espécies do catálogo.
     */
    public List<PokemonDesconhecido> listarCatalogo(TipoPokemon tipo, String trechoNome, Boolean apenasCapturados,
                                                    EstrategiaOrdenacao estrategia, boolean crescente) {
        List<PokemonDesconhecido> filtrados = catalogo.filtrar(tipo, trechoNome, apenasCapturados, colecao);
        EstrategiaOrdenacao ativa = (estrategia != null) ? estrategia : estrategiasDisponiveis.get(0);
        return ativa.ordenar(filtrados, crescente);
    }

    /**
     * Retorna a lista de estratégias de ordenação disponíveis no sistema.
     *
     * @return Lista imutável de estratégias.
     */
    public List<EstrategiaOrdenacao> getEstrategiasDisponiveis() {
        return estrategiasDisponiveis;
    }

    public boolean isColecaoVazia() {
        return colecao.estaVazia();
    }

    public int getTotalEspecies() {
        return catalogo.getTotalEspecies();
    }

    public int getTotalEspeciesCapturadas() {
        return colecao.getTotalEspeciesDistintas();
    }

    public int getTotalCapturados() {
        return colecao.getTotalCapturados();
    }

    public boolean possuiEspecie(int numero) {
        return colecao.possuiEspecie(numero);
    }

    public int contarPorEspecie(int numero) {
        return colecao.contarPorEspecie(numero);
    }

    public Map<TipoPokemon, Integer> contarPorTipo() {
        return colecao.contarPorTipo();
    }

    public Catalogo getCatalogo() {
        return catalogo;
    }

    public Colecao getColecao() {
        return colecao;
    }
}
