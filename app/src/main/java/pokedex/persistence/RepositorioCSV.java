package pokedex.persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import pokedex.exception.ArquivoInvalidoException;
import pokedex.exception.FalhaGravacaoException;

/**
 * Classe abstrata base para leitura e gravação de dados em arquivos CSV separados por ponto e vírgula.
 * Centraliza operações de E/S em UTF-8 e delega às subclasses a conversão e formatação de cada registro.
 *
 * @param <T> Tipo de entidade manipulada pelo repositório.
 */
public abstract class RepositorioCSV<T> {

    /** Delimitador padrão entre colunas nos arquivos CSV da Pokédex. */
    protected static final String SEPARADOR = ";";

    /**
     * Lê todos os registros de um arquivo CSV no sistema de arquivos.
     *
     * @param caminho Caminho do arquivo CSV.
     * @return Lista de objetos reconstruídos a partir das linhas do arquivo.
     * @throws ArquivoInvalidoException Se o arquivo não existir, não puder ser lido ou tiver formato inválido.
     */
    protected List<T> lerArquivo(Path caminho) throws ArquivoInvalidoException {
        if (caminho == null || !Files.exists(caminho) || Files.isDirectory(caminho)) {
            throw new ArquivoInvalidoException("Arquivo não encontrado: " + caminho);
        }
        try (BufferedReader leitor = Files.newBufferedReader(caminho, StandardCharsets.UTF_8)) {
            return lerDeReader(leitor, caminho.toString());
        } catch (IOException e) {
            throw new ArquivoInvalidoException("Não foi possível ler o arquivo: " + caminho, e);
        }
    }

    /**
     * Lê todos os registros a partir de um fluxo de entrada (por exemplo, recurso empacotado no classpath).
     *
     * @param fluxo  Fluxo de leitura do CSV.
     * @param origem Nome identificador da origem para mensagens de erro.
     * @return Lista de objetos reconstruídos.
     * @throws ArquivoInvalidoException Se o fluxo for nulo ou contiver linhas mal formatadas.
     */
    protected List<T> lerStream(InputStream fluxo, String origem) throws ArquivoInvalidoException {
        if (fluxo == null) {
            throw new ArquivoInvalidoException("Recurso não encontrado: " + origem);
        }
        try (BufferedReader leitor = new BufferedReader(new InputStreamReader(fluxo, StandardCharsets.UTF_8))) {
            return lerDeReader(leitor, origem);
        } catch (IOException e) {
            throw new ArquivoInvalidoException("Não foi possível ler o recurso: " + origem, e);
        }
    }

    /**
     * Grava a lista de itens em um arquivo CSV, escrevendo o cabeçalho seguido de uma linha por registro.
     *
     * @param caminho Caminho do arquivo de destino.
     * @param itens   Lista de objetos a serem persistidos.
     * @throws FalhaGravacaoException Se ocorrer erro de permissão ou falha de escrita em disco.
     */
    protected void gravarArquivo(Path caminho, List<T> itens) throws FalhaGravacaoException {
        if (caminho == null) {
            throw new FalhaGravacaoException("Caminho de destino inválido para gravação.");
        }
        try {
            Path diretorioPai = caminho.toAbsolutePath().getParent();
            if (diretorioPai != null && !Files.exists(diretorioPai)) {
                Files.createDirectories(diretorioPai);
            }
            try (BufferedWriter escritor = Files.newBufferedWriter(caminho, StandardCharsets.UTF_8)) {
                escritor.write(getCabecalho());
                escritor.newLine();
                for (T item : itens) {
                    escritor.write(formatarLinha(item));
                    escritor.newLine();
                }
            }
        } catch (IOException | SecurityException e) {
            throw new FalhaGravacaoException("Não foi possível gravar o arquivo " + caminho + ".", e);
        }
    }

    private List<T> lerDeReader(BufferedReader leitor, String origem)
            throws IOException, ArquivoInvalidoException {
        String primeiraLinha = leitor.readLine();
        if (primeiraLinha == null) {
            throw new ArquivoInvalidoException("Arquivo CSV vazio: " + origem);
        }

        // Remove eventual BOM UTF-8 do início do arquivo
        String cabecalhoLido = primeiraLinha.replace("\uFEFF", "").trim();
        if (!cabecalhoLido.equalsIgnoreCase(getCabecalho())) {
            throw new ArquivoInvalidoException(
                    "Cabeçalho inválido em " + origem + ". Esperado: \"" + getCabecalho() + "\".");
        }

        List<T> registros = new ArrayList<>();
        String linha;
        int numeroLinha = 1;
        while ((linha = leitor.readLine()) != null) {
            numeroLinha++;
            if (linha.isBlank()) {
                continue;
            }
            registros.add(converterLinha(linha, numeroLinha));
        }
        return registros;
    }

    /**
     * Retorna o cabeçalho esperado na primeira linha do CSV.
     *
     * @return Cabeçalho do CSV.
     */
    protected abstract String getCabecalho();

    /**
     * Converte uma linha de dados do CSV na entidade correspondente.
     *
     * @param linha       Conteúdo textual da linha.
     * @param numeroLinha Número da linha no arquivo (1-based) para detalhamento de erros.
     * @return Objeto reconstruído.
     * @throws ArquivoInvalidoException Se a linha estiver mal formatada ou com valores inválidos.
     */
    protected abstract T converterLinha(String linha, int numeroLinha) throws ArquivoInvalidoException;

    /**
     * Converte uma entidade em uma linha pronta para gravação no CSV.
     *
     * @param item Objeto a ser serializado.
     * @return Linha CSV formatada.
     */
    protected abstract String formatarLinha(T item);
}
