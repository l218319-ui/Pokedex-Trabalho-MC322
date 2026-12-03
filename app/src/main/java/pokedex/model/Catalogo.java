package pokedex.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import pokedex.exception.PokemonNaoEncontradoException;

/**
 * Gerencia o catálogo oficial das espécies de Pokémon disponíveis na Pokédex de Kanto.
 * Oferece busca por número ou nome e filtragem combinada.
 */
public class Catalogo {

    private final List<PokemonDesconhecido> especies;
    private final Map<Integer, PokemonDesconhecido> porNumero;
    private final Map<String, PokemonDesconhecido> porNome;

    /**
     * Inicializa o catálogo a partir da lista de espécies carregadas.
     *
     * @param especies Lista de espécies do catálogo.
     * @throws IllegalArgumentException Se a lista for nula ou vazia.
     */
    public Catalogo(List<PokemonDesconhecido> especies) {
        if (especies == null || especies.isEmpty()) {
            throw new IllegalArgumentException("O catálogo não pode ser inicializado sem espécies.");
        }
        List<PokemonDesconhecido> copiaOrdenada = new ArrayList<>(especies);
        Collections.sort(copiaOrdenada);

        this.especies = Collections.unmodifiableList(copiaOrdenada);
        this.porNumero = new HashMap<>();
        this.porNome = new HashMap<>();

        for (PokemonDesconhecido pokemon : copiaOrdenada) {
            porNumero.put(pokemon.getNumero(), pokemon);
            porNome.put(pokemon.getNome().toLowerCase(Locale.ROOT), pokemon);
        }
    }

    /**
     * Retorna todas as espécies do catálogo em ordem numérica crescente.
     *
     * @return Lista imutável de espécies.
     */
    public List<PokemonDesconhecido> listarTodos() {
        return especies;
    }

    /**
     * Retorna a quantidade total de espécies cadastradas no catálogo.
     *
     * @return Total de espécies.
     */
    public int getTotalEspecies() {
        return especies.size();
    }

    /**
     * Busca uma espécie pelo número oficial na Pokédex (1 a 151).
     *
     * @param numero Número da espécie.
     * @return Espécie correspondente.
     * @throws PokemonNaoEncontradoException Se o número estiver fora do intervalo ou não existir no catálogo.
     */
    public PokemonDesconhecido buscarPorNumero(int numero) throws PokemonNaoEncontradoException {
        if (numero < 1 || numero > 151) {
            throw new PokemonNaoEncontradoException(
                    "Número inválido: informe um valor entre 1 e 151 (recebido: " + numero + ").");
        }
        PokemonDesconhecido encontrado = porNumero.get(numero);
        if (encontrado == null) {
            throw new PokemonNaoEncontradoException("Nenhum Pokémon encontrado com o número " + numero + ".");
        }
        return encontrado;
    }

    /**
     * Busca uma espécie pelo nome exato, sem diferenciar maiúsculas de minúsculas.
     *
     * @param nome Nome da espécie.
     * @return Espécie correspondente.
     * @throws PokemonNaoEncontradoException Se o nome for vazio ou não existir no catálogo.
     */
    public PokemonDesconhecido buscarPorNome(String nome) throws PokemonNaoEncontradoException {
        if (nome == null || nome.isBlank()) {
            throw new PokemonNaoEncontradoException("Informe o nome ou o número do Pokémon para buscar.");
        }
        String chave = nome.trim().toLowerCase(Locale.ROOT);
        PokemonDesconhecido encontrado = porNome.get(chave);
        if (encontrado == null) {
            throw new PokemonNaoEncontradoException("Pokémon \"" + nome.trim() + "\" não encontrado no catálogo.");
        }
        return encontrado;
    }

    /**
     * Busca uma espécie interpretando a entrada do usuário como número (se for inteira) ou nome.
     *
     * @param entrada Texto digitado pelo usuário.
     * @return Espécie correspondente.
     * @throws PokemonNaoEncontradoException Se o campo estiver vazio ou não corresponder a nenhuma espécie.
     */
    public PokemonDesconhecido buscarPorTexto(String entrada) throws PokemonNaoEncontradoException {
        if (entrada == null || entrada.isBlank()) {
            throw new PokemonNaoEncontradoException("Informe o nome ou o número (1 a 151) de um Pokémon.");
        }
        String texto = entrada.trim();
        if (texto.startsWith("#")) {
            texto = texto.substring(1).trim();
        }
        if (texto.matches("-?\\d+")) {
            try {
                int numero = Integer.parseInt(texto);
                return buscarPorNumero(numero);
            } catch (NumberFormatException e) {
                throw new PokemonNaoEncontradoException("Número de Pokémon inválido: " + entrada.trim(), e);
            }
        }
        return buscarPorNome(texto);
    }

    /**
     * Filtra as espécies do catálogo combinando tipo, trecho do nome e situação de captura.
     *
     * @param tipo             Tipo desejado (ou {@code null} para qualquer tipo).
     * @param trechoNome       Trecho do nome (ou {@code null}/vazio para ignorar).
     * @param apenasCapturados {@code true} para apenas capturados, {@code false} para não capturados,
     *                         ou {@code null} para todas as situações.
     * @param colecao          Coleção atual do treinador usada para verificar a situação de captura.
     * @return Nova lista com as espécies que atendem a todos os critérios informados.
     */
    public List<PokemonDesconhecido> filtrar(TipoPokemon tipo, String trechoNome,
                                             Boolean apenasCapturados, Colecao colecao) {
        String filtroNome = (trechoNome == null) ? "" : trechoNome.trim().toLowerCase(Locale.ROOT);
        List<PokemonDesconhecido> resultado = new ArrayList<>();

        for (PokemonDesconhecido pokemon : especies) {
            if (tipo != null && !pokemon.getTipos().contains(tipo)) {
                continue;
            }
            if (!filtroNome.isEmpty() && !pokemon.getNome().toLowerCase(Locale.ROOT).contains(filtroNome)) {
                continue;
            }
            if (apenasCapturados != null && colecao != null) {
                boolean capturado = colecao.possuiEspecie(pokemon.getNumero());
                if (apenasCapturados != capturado) {
                    continue;
                }
            }
            resultado.add(pokemon);
        }
        return resultado;
    }
}
