# Simulador de Alocação de Memória

Atividade prática de alocação de memória da disciplina CK0234 — Sistemas Operacionais (UFC).

O simulador representa a memória física como uma lista de blocos e implementa a alocação com
**First Fit**, **Best Fit**, **Worst Fit** e **Next Fit**, a liberação com coalescência, a
desfragmentação (`defrag init`, `end` e `opt`) e as estatísticas de fragmentação externa. Há dois
programas, que usam o mesmo núcleo:

- o **simulador de linha de comando**, interativo ou executando um roteiro;
- a **simulação visual passo a passo**, em uma janela, que executa o mesmo roteiro um comando por vez.

As decisões de implementação (classes, estruturas de dados e padrões) estão em
[DECISOES.md](DECISOES.md).

## Requisitos

- **JDK 21** para compilar. O projeto fixa a versão 21 da linguagem; o Gradle encontra sozinho um JDK 21
  instalado nos locais comuns ou em `JAVA_HOME`. Para apenas executar o pacote já gerado, basta Java 21
  ou mais novo.
- **Internet na primeira execução**, para o Gradle Wrapper baixar o Gradle 9.6.1 e o JUnit. Não é
  preciso instalar o Gradle.
- Nenhuma outra biblioteca: a interface gráfica usa apenas o Swing do JDK.

Nos exemplos abaixo, `./gradlew` é o comando no Linux e no macOS. No Windows, use `.\gradlew.bat` com
os mesmos argumentos (no PowerShell ou no Prompt de Comando). Todos os comandos são executados na
raiz do projeto, e os caminhos de roteiro são relativos a ela.

## Compilar e testar

```bash
./gradlew build
```

Compila o código e executa a suíte de testes (247 testes JUnit 5). Para executar só os testes:

```bash
./gradlew test
```

O relatório fica em `build/reports/tests/test/index.html`. Se nada mudou, o Gradle pula os testes já
aprovados; `./gradlew test --rerun` força a execução de novo. Os testes da interface desenham em
memória e não abrem janelas.

## Simulador de linha de comando

### Sessão interativa

```bash
./gradlew -q --console=plain run
```

`-q` esconde as mensagens do Gradle e `--console=plain` evita que a barra de progresso do Gradle se
misture ao prompt. O programa mostra `> ` e espera um comando por linha. Para sair, encerre a entrada:
**Ctrl+D** no Linux e no macOS, **Ctrl+Z** seguido de Enter no Windows.

Exemplo:

```
> init 64
> alloc 10 first
> alloc 8 first
> freeid 2
> alloc 6 best
> show
Mapa de Memória (64 bytes)
------------------------------------------------------------------
[################................................................]
[1111111111333333................................................]
------------------------------------------------------------------
Blocos ativos: [id=1] @0 +10B (usado=10B) | [id=3] @10 +6B (usado=6B)
== Estatísticas ==
Tamanho total: 64 bytes
Ocupado: 16 bytes | Livre: 48 bytes
Buracos (fragmentação externa): 1
Maior buraco livre: 48 bytes
Uso efetivo: 25.00%
```

Comandos que dão certo (`init`, `alloc`, `freeid`, `freeaddr`) não imprimem nada, como no exemplo;
aparecem apenas as saídas de `show`, `stats` e `defrag` e as mensagens de erro, que começam com
`Erro:` e nunca alteram a memória.

### Executar um roteiro

Passe o caminho do roteiro como único argumento:

```bash
./gradlew -q run --args="roteiros/sessao-exemplo.cmd"
```

No Windows: `.\gradlew.bat -q run --args="roteiros\sessao-exemplo.cmd"`.

Cada comando executado é mostrado com `> ` antes da sua saída, como se tivesse sido digitado. Linhas em
branco e comentários (`#`) são ignorados.

Também é possível redirecionar o roteiro para a entrada padrão
(`./gradlew -q run < roteiros/sessao-exemplo.cmd`), mas nesse caso o programa está no modo interativo:
os comandos não são mostrados, apenas os prompts.

### Códigos de saída

| Código | Situação |
|---|---|
| 0 | Sessão ou roteiro executado (erros de comando dentro dele não mudam o código). |
| 1 | O arquivo de roteiro não pôde ser lido. |
| 2 | Uso incorreto: mais de um argumento. |

Pelo Gradle, um código diferente de 0 aparece como falha da tarefa `run`; pelos scripts do pacote
(abaixo), o código é devolvido diretamente.

## Simulação visual

```bash
./gradlew runVisual
```

A janela abre já com `roteiros/exemplo-nextfit.cmd` carregado. Para abrir outro roteiro:

- clique em **Abrir roteiro…** e escolha o arquivo (`.cmd` ou `.txt`);
- ou arraste o arquivo para qualquer ponto da janela;
- ou passe o caminho ao iniciar: `./gradlew runVisual --args="roteiros/comparativo.cmd"`.

Na simulação, cada comando do roteiro é um passo; `show` e `stats` são ignorados, porque a tela já
mostra o mapa e as estatísticas.

| Controle | Teclado | O que faz |
|---|---|---|
| Avançar | → | Executa o próximo comando. |
| Voltar | ← | Desfaz o último passo e restaura exatamente o estado anterior, inclusive ids e ponteiro do Next Fit. |
| Reproduzir / Pausar | Espaço | Avança sozinho a cada intervalo e para no fim do roteiro. Avançar ou voltar manualmente pausa a reprodução. |
| Intervalo (`a cada … segundos`) | — | Segundos entre os passos da reprodução; aceita decimais com vírgula ou ponto, como `0,5`. Um valor inválido fica com a borda vermelha e não é usado. |
| Reiniciar | Home | Volta ao estado anterior ao primeiro comando. |
| Lista do roteiro | clique | Vai direto ao passo clicado. |
| Animações | — | Liga ou desliga as transições entre passos (blocos deslizando no `defrag`, por exemplo). |
| Comparar os 4 algoritmos | — | Mostra quatro mapas, um por algoritmo: em cada um, todo `alloc` do roteiro usa aquele algoritmo. |

A tela mostra o comando atual, "passo X de Y", uma frase explicando o que o passo fez, o mapa da
memória com escala de endereços e uma cor por bloco, os buracos examinados e o escolhido no `alloc`, a
área liberada ou unida pela coalescência, os blocos movidos pelo `defrag`, o ponteiro do Next Fit
(quando o roteiro usa `next`), as estatísticas e as mensagens de erro. Passar o mouse sobre um bloco
mostra id, início, fim e tamanho. A janela tem tamanho mínimo de 1000 × 700 pixels.

## Pacote para executar sem o Gradle

```bash
./gradlew installDist
```

Gera `build/install/simulador-alocacao/`, com:

| Caminho | Conteúdo |
|---|---|
| `bin/simulador-alocacao` (e `.bat`) | Simulador de linha de comando. |
| `bin/simulador-alocacao-visual` (e `.bat`) | Simulação visual. |
| `lib/simulador-alocacao-1.0.0.jar` | O programa. |
| `roteiros/` | Os roteiros de exemplo. |

Exemplos, a partir dessa pasta:

```bash
cd build/install/simulador-alocacao
bin/simulador-alocacao
bin/simulador-alocacao roteiros/comparativo.cmd
bin/simulador-alocacao-visual roteiros/defrag-opt.cmd
```

No Windows: `bin\simulador-alocacao.bat roteiros\comparativo.cmd`. Os scripts usam o Java de
`JAVA_HOME` ou, se a variável não existir, o `java` do `PATH`; opções da JVM podem ser passadas em
`JAVA_OPTS`. A simulação visual sem argumento carrega `roteiros/exemplo-nextfit.cmd` se ele existir na
pasta atual.

`./gradlew distZip` gera o mesmo conteúdo compactado em `build/distributions/simulador-alocacao-1.0.0.zip`.

## Roteiros

Um roteiro é um arquivo de texto (UTF-8) com um comando por linha, na mesma sintaxe da linha de comando.
Linhas em branco e linhas iniciadas por `#` são ignoradas. Comandos e argumentos aceitam maiúsculas.

| Comando | Efeito |
|---|---|
| `init <tamanho>` | Cria a memória com um único buraco. Deve ser o primeiro comando; repetido, reinicia tudo, inclusive ids e ponteiro do Next Fit. |
| `alloc <tamanho> <first\|best\|worst\|next>` | Aloca um bloco com o algoritmo indicado. Ids começam em 1 e nunca são reaproveitados. |
| `freeid <id>` | Libera o bloco com esse id e une buracos vizinhos. |
| `freeaddr <endereço>` | Libera o bloco que começa nesse endereço. |
| `show` | Mapa (uso e ids), blocos ativos e estatísticas. |
| `stats` | Apenas as estatísticas. |
| `defrag <init\|end\|opt>` | Compacta: espaço livre no início, no fim, ou na posição que move menos bytes. Mostra `Blocos movidos: X \| Memória deslocada: Y B`. |

Roteiros incluídos em `roteiros/`:

| Arquivo | Conteúdo |
|---|---|
| `sessao-exemplo.cmd` | Alocações com First Fit, uma liberação e um Best Fit, terminando em `show`. |
| `exemplo-nextfit.cmd` | Next Fit em 32 bytes, com a busca dando a volta no fim da memória (roteiro inicial da simulação visual). |
| `defrag-init.cmd`, `defrag-end.cmd`, `defrag-opt.cmd` | As três opções de `defrag` sobre a mesma memória, uma por arquivo. |
| `comparativo.cmd` | O mesmo cenário com os quatro algoritmos; o último bloco cai em um lugar diferente em cada um. |

Cada roteiro começa com comentários que dizem o resultado esperado.

## Estrutura do projeto

```
src/main/java/br/ufc/so/alocacao/
  nucleo/     memória, blocos, algoritmos de alocação, liberação, defrag e estatísticas
  comandos/   interpretador de comandos, usado pela linha de comando e pela simulação visual
  cli/        simulador de linha de comando
  visual/     simulação visual (Swing)
src/test/java/br/ufc/so/alocacao/   testes JUnit 5
roteiros/     roteiros de exemplo
```
