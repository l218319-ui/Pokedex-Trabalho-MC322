package pokedex.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Gerencia a coleção pessoal de Pokémon capturados pelo treinador.
 * Mantém operações de adição, remoção, filtragem e estatísticas de progresso.
 */
public class Colecao {

    private final List<PokemonConhecido> capturados;

    /**
     * Cria uma coleção inicialmente vazia.
     */
    public Colecao() {
        this.capturados = new ArrayList<>();
    }

    /**
     * Cria uma coleção inicializada com uma lista de Pokémon já capturados.
     *
     * @param iniciais Lista inicial de exemplares capturados.
     */
    public Colecao(List<PokemonConhecido> iniciais) {
        this.capturados = new ArrayList<>();
        if (iniciais != null) {
            for (PokemonConhecido pokemon : iniciais) {
                if (pokemon != null) {
                    this.capturados.add(pokemon);
                }
            }
        }
    }

    /**
     * Adiciona um novo Pokémon capturado à coleção.
     *
     * @param pokemon Exemplar a ser adicionado.
     * @throws IllegalArgumentException Se o Pokémon informado for nulo.
     */
    public void adicionar(PokemonConhecido pokemon) {
        if (pokemon == null) {
            throw new IllegalArgumentException("Não é possível adicionar um Pokémon nulo à coleção.");
        }
        capturados.add(pokemon);
    }

    /**
     * Remove (liberta) um exemplar específico da coleção.
     *
     * @param pokemon Exemplar a ser removido.
     * @return {@code true} se o Pokémon foi encontrado e removido; {@code false} caso contrário.
     */
    public boolean remover(PokemonConhecido pokemon) {
        if (pokemon == null) {
            return false;
        }
        return capturados.remove(pokemon);
    }

    /**
     * Remove um exemplar da coleção pelo seu identificador único.
     *
     * @param id Identificador do exemplar.
     * @return {@code true} se o exemplar foi removido; {@code false} caso contrário.
     */
    public boolean removerPorId(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }
        return capturados.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Retorna uma visão imutável de todos os Pokémon presentes na coleção.
     *
     * @return Lista imutável de exemplares capturados.
     */
    public List<PokemonConhecido> listarTodos() {
        return Collections.unmodifiableList(capturados);
    }

    /**
     * Verifica se a coleção não possui nenhum Pokémon capturado.
     *
     * @return {@code true} se a coleção estiver vazia.
     */
    public boolean estaVazia() {
        return capturados.isEmpty();
    }

    /**
     * Retorna o número total de exemplares capturados (incluindo espécies repetidas).
     *
     * @return Total de exemplares na coleção.
     */
    public int getTotalCapturados() {
        return capturados.size();
    }

    /**
     * Retorna quantas espécies distintas da Pokédex (entre 0 e 151) já foram capturadas.
     *
     * @return Quantidade de espécies únicas capturadas.
     */
    public int getTotalEspeciesDistintas() {
        Set<Integer> numeros = new HashSet<>();
        for (PokemonConhecido pokemon : capturados) {
            numeros.add(pokemon.getNumero());
        }
        return numeros.size();
    }

    /**
     * Verifica se o treinador possui ao menos um exemplar da espécie informada.
     *
     * @param numero Número da espécie na Pokédex.
     * @return {@code true} se houver ao menos um exemplar capturado.
     */
    public boolean possuiEspecie(int numero) {
        for (PokemonConhecido pokemon : capturados) {
            if (pokemon.getNumero() == numero) {
                return true;
            }
        }
        return false;
    }

    /**
     * Conta quantos exemplares de uma determinada espécie existem na coleção.
     *
     * @param numero Número da espécie na Pokédex.
     * @return Quantidade de exemplares da espécie.
     */
    public int contarPorEspecie(int numero) {
        int total = 0;
        for (PokemonConhecido pokemon : capturados) {
            if (pokemon.getNumero() == numero) {
                total++;
            }
        }
        return total;
    }

    /**
     * Calcula a quantidade de Pokémon capturados por tipo elemental.
     * Pokémon com dois tipos são contabilizados em ambos os tipos.
     *
     * @return Mapa imutável com a contagem para cada {@link TipoPokemon} presente (valor maior que zero).
     */
    public Map<TipoPokemon, Integer> contarPorTipo() {
        Map<TipoPokemon, Integer> contagem = new EnumMap<>(TipoPokemon.class);
        for (PokemonConhecido pokemon : capturados) {
            for (TipoPokemon tipo : pokemon.getTipos()) {
                contagem.merge(tipo, 1, Integer::sum);
            }
        }
        return Collections.unmodifiableMap(contagem);
    }

    /**
     * Filtra os Pokémon da coleção por tipo, gênero e/ou trecho do nome ou apelido.
     *
     * @param tipo       Tipo desejado (ou {@code null} para qualquer tipo).
     * @param genero     Gênero desejado (ou {@code null} para qualquer gênero).
     * @param trechoNome Trecho do nome ou apelido (ou {@code null}/vazio para ignorar).
     * @return Nova lista contendo apenas os exemplares que atendem a todos os critérios.
     */
    public List<PokemonConhecido> filtrar(TipoPokemon tipo, GeneroPokemon genero, String trechoNome) {
        String filtroNome = (trechoNome == null) ? "" : trechoNome.trim().toLowerCase(Locale.ROOT);
        List<PokemonConhecido> resultado = new ArrayList<>();

        for (PokemonConhecido pokemon : capturados) {
            if (tipo != null && !pokemon.getTipos().contains(tipo)) {
                continue;
            }
            if (genero != null && pokemon.getGenero() != genero) {
                continue;
            }
            if (!filtroNome.isEmpty()) {
                boolean bateNome = pokemon.getNome().toLowerCase(Locale.ROOT).contains(filtroNome);
                boolean bateApelido = pokemon.getApelido().toLowerCase(Locale.ROOT).contains(filtroNome);
                if (!bateNome && !bateApelido) {
                    continue;
                }
            }
            resultado.add(pokemon);
        }
        return resultado;
    }
}
