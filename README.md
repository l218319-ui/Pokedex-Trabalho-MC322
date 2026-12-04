# Pokédex em Java — Projeto Final (MC322A)

Enciclopédia interativa de Pokémon da 1ª geração (151 espécies de Kanto) desenvolvida em Java com interface gráfica em JavaFX inspirada na Pokédex clássica de 1997, construída com Gradle para a disciplina **MC322A — Programação Orientada a Objetos** (IC/Unicamp).

## Integrantes do Grupo

| Nome Completo | RA | Usuário GitHub |
| :--- | :--- | :--- |
| Victor Rimes Soares Pinto | 301314 | `VictorRimes` |
| Laura Gonçalves Póvoas | 218319 | `l218319-ui` |
| Yohan Francieira Silvânio da Rocha | 238967 | `YohanFr18` |

## Conceitos de POO Aplicados

* **Polimorfismo e Relacionamentos**: hierarquia `Pokemon` (`PokemonDesconhecido` para espécies do catálogo e `PokemonConhecido` para exemplares capturados), hierarquia `RepositorioCSV<T>`, além de agregação e composição em `Catalogo`, `Colecao` e `PokedexController`.
* **Classes Abstratas (2)**:
  * `pokedex.model.Pokemon`
  * `pokedex.persistence.RepositorioCSV`
* **Interfaces**:
  * Interface implementada pelo grupo: `pokedex.strategy.EstrategiaOrdenacao` (6 implementações concretas).
  * Interfaces da biblioteca padrão utilizadas: `Comparable<Pokemon>`, `Comparator`, `List`, `Set`, `Map`, `Runnable` e `Consumer`.
* **Padrão de Projeto (Strategy)**: ordenação polimórfica de listas de Pokémon por **número, nome, ataque, defesa, peso e altura** (crescente ou decrescente) sem alterar a coleção salva (`pokedex.strategy`).
* **Tratamento de Exceções (4 exceções próprias)**:
  * `PokemonNaoEncontradoException` (busca inválida ou inexistente no catálogo)
  * `CapturaInvalidaException` (apelido > 12 caracteres, caracteres inválidos ou gênero incompatível com a espécie)
  * `ArquivoInvalidoException` (CSV ausente, mal formatado ou espécie desconhecida na coleção)
  * `FalhaGravacaoException` (erro de escrita em `colecao.csv`, mantendo os dados em memória)
* **Persistência em Arquivos (Leitura e Gravação CSV)**:
  * Leitura do catálogo oficial das 151 espécies em `app/src/main/resources/data/catalogo_kanto.csv`.
  * Leitura e gravação automática da coleção pessoal em `colecao.csv` ao capturar, libertar e sair.
* **Interface Gráfica (JavaFX)**: 4 menus principais (*Minha Coleção*, *Adicionar Novo Pokémon*, *Pokémons Disponíveis* e *Sair*), implementando todas as funções **F01 a F18** da especificação.

## Ajustes em Relação ao UML da Atividade 2/3

Durante a implementação, foram mantidos pequenos refinamentos de nomenclatura e modularização sem alterar o comportamento especificado:

* A subclasse de exemplar capturado foi mantida como `PokemonConhecido` (em par simétrico com `PokemonDesconhecido`, no lugar de `PokemonCapturado`), e a enumeração de gênero como `GeneroPokemon` (em par com `TipoPokemon`, no lugar de `Genero`).
* A camada de interface (`pokedex.ui`) foi modularizada em um ponto de entrada (`Main`) e três painéis especializados (`PainelMinhaColecao`, `PainelAdicionarPokemon` e `PainelPokemonsDisponiveis`) estilizados com `pokedex.css`.
* Em `gradle.properties`, `org.gradle.configuration-cache` foi definido como `false` devido à incompatibilidade do plugin `org.openjfx.javafxplugin` com o cache de configuração na tarefa `:app:run`.

## Pré-requisitos

* **JDK 25+** (o projeto usa Gradle com toolchain Java 25 e JavaFX 25).

## Como Executar

### Interface Gráfica

No Windows (CMD):

```bat
gradlew.bat run
```

No Windows (PowerShell):

```powershell
.\gradlew.bat run
```

No Linux / macOS:

```bash
./gradlew run
```

### Compilação e Testes Unitários (JUnit 6)

O projeto é compilado com `-Xlint:all` (zero warnings) e conta com suíte de testes unitários em `app/src/test/java` cobrindo modelo, catálogo, coleção, estratégias de ordenação, persistência CSV e controlador:

```bat
gradlew.bat check
```

*(ou `./gradlew check` no Linux/macOS)*
