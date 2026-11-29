# Simulador de Paginação

Atividade prática de paginação da disciplina CK0234 — Sistemas Operacionais (UFC).

Simula os algoritmos de substituição de páginas **FIFO**, **LRU**, **Ótimo**, **Segunda Chance
(Clock)**, **NRU**, **LFU** e **MFU** sobre uma cadeia de referências lida de um arquivo `.trace`, e
calcula faltas de página, taxa de faltas, evicções e escritas em disco. Há dois programas, que usam o
mesmo núcleo:

- `pager`: o simulador de linha de comando;
- `pager-visual`: a simulação visual passo a passo, em uma janela.

As decisões de implementação estão em [DECISOES.md](DECISOES.md) (também em PDF, `DECISOES.pdf`).

## Requisitos

- **JDK 21** para compilar. O Gradle encontra um JDK 21 instalado nos locais comuns ou em `JAVA_HOME`.
  Para apenas executar o pacote já gerado, basta Java 21 ou mais novo.
- **Internet na primeira execução**, para o Gradle Wrapper baixar o Gradle 9.6.1 e o JUnit. Não é
  preciso instalar o Gradle.
- Nenhuma outra biblioteca: a interface gráfica usa apenas o Swing do JDK.

Os comandos abaixo são executados na raiz do projeto. No Windows, use `.\gradlew.bat` no lugar de
`./gradlew`, com os mesmos argumentos.

## Compilar e testar

```bash
./gradlew build
```

Compila e executa a suíte de testes (197 testes JUnit 5), que inclui todos os valores de referência do
enunciado. Só os testes: `./gradlew test` (relatório em `build/reports/tests/test/index.html`;
`--rerun` força a execução mesmo sem mudanças). Os testes da interface desenham em memória e não abrem
janelas.

## Gerar o `pager`

```bash
./gradlew installDist
```

Gera `build/install/pager/`:

| Caminho | Conteúdo |
|---|---|
| `bin/pager` (e `pager.bat`) | Simulador de linha de comando: o `./pager` do enunciado. |
| `bin/pager-visual` (e `.bat`) | Simulação visual. |
| `lib/simulador-paginacao-1.0.0.jar` | O programa. |
| `traces/` | `silberschatz2001.trace`, `belady.trace` e `escritas.trace`. |

Os scripts usam o Java de `JAVA_HOME` ou, sem a variável, o `java` do `PATH`. `./gradlew distZip` gera
o mesmo conteúdo em `build/distributions/pager-1.0.0.zip`.

## Simulador de linha de comando

```bash
build/install/pager/bin/pager --algo <ALGO> --frames <N> --trace <arquivo> [--verbose]
```

| Opção | Valor |
|---|---|
| `--algo` | `fifo`, `lru`, `opt` (Ótimo), `clock` (Segunda Chance), `nru`, `lfu` ou `mfu`; aceita maiúsculas. |
| `--frames` | número de frames da memória física, inteiro ≥ 1. |
| `--trace` | caminho do arquivo de referências. |
| `--verbose` | opcional: uma linha por referência antes do resumo. |

As opções podem vir em qualquer ordem. Exemplo do enunciado:

```bash
build/install/pager/bin/pager --algo lru --frames 3 --trace traces/silberschatz2001.trace
```

```
Algoritmo: LRU
Frames: 3
Referências: 20
Faltas de página: 12
Taxa de faltas: 60.00%
Evicções: 9
Escritas em disco: 0
Conjunto residente final:
frame_ids:   0   1   2
page_ids:    1   0   7
```

Com `--verbose`, antes do resumo, cada linha traz o passo, a página referenciada com o tipo de acesso
(`R` ou `W`), o conteúdo dos frames 0, 1, 2… (`.` = vazio) e o resultado:

```
 4  ref=2R  [2 0 1]  falta (remove 7)
 5  ref=0R  [2 0 1]  acerto
```

Quando a página removida estava modificada, a linha termina em `falta (remove 1, escrita em disco)`.
No conjunto residente final, frames que nunca foram ocupados aparecem como `.`.

Sem gerar o pacote, o mesmo programa roda pelo Gradle:

```bash
./gradlew -q run --args="--algo lru --frames 3 --trace traces/silberschatz2001.trace --verbose"
```

Para executar todos os algoritmos nos dois traços, com 3 e 4 frames:

```bash
for t in silberschatz2001 belady; do for f in 3 4; do for a in fifo lru opt clock nru lfu mfu; do
  build/install/pager/bin/pager --algo $a --frames $f --trace traces/$t.trace; echo
done; done; done
```

### Erros

Argumento ausente, repetido ou inválido (`--frames 0`, algoritmo desconhecido…) mostra `Erro: …` e a
linha de uso em `stderr`. Arquivo inexistente, linha inválida no `.trace` (informada como
`arquivo:linha`) ou arquivo sem referências mostram `Erro: …`. Em todos os casos nada é impresso em
`stdout` e o código de saída é **2**; uma execução sem erros termina com **0**. Pelo Gradle, um código
diferente de 0 aparece como falha da tarefa `run`.

## Formato do `.trace`

Uma referência por linha: o número da página e, opcionalmente, o tipo de acesso, `R` (leitura) ou `W`
(escrita), separado ou não por espaço. Sem letra, é leitura. Linhas em branco e linhas que começam com
`#` são ignoradas.

```
# comentário
7
0 R
1 W
2w
```

## Simulação visual

```bash
./gradlew runVisual
```

Abre com `traces/silberschatz2001.trace`, FIFO e 3 frames. Aceita as mesmas opções do `pager` para
abrir com outra configuração (`--verbose` é ignorado):

```bash
./gradlew runVisual --args="--algo fifo --frames 3 --trace traces/belady.trace"
build/install/pager/bin/pager-visual --algo clock --frames 3 --trace traces/escritas.trace
```

Na janela, algoritmo e número de frames são escolhidos na barra superior; trocar um deles refaz a
simulação e mantém o passo mostrado. Outro traço é aberto pelo botão **Abrir traço…** ou arrastando o
arquivo para a janela.

| Controle | Teclado | O que faz |
|---|---|---|
| Avançar | → | Processa a próxima referência. |
| Voltar | ← | Volta um passo. |
| Reproduzir / Pausar | Espaço | Avança sozinho; a barra **Velocidade** ajusta o intervalo (0,15 s a 1,5 s por passo). |
| Reiniciar | Home | Volta para antes da primeira referência. |
| Ir ao fim | End | Executa tudo de uma vez. |
| Clique numa coluna da tabela | — | Vai ao passo daquela referência. |
| Animações | — | Liga ou desliga a transição ao avançar (a página que sai desce até "Saiu" e a nova aparece). |
| Comparar | — | Mostra um segundo lado (B) com algoritmo e frames próprios, avançando junto com o primeiro. |

A tela mostra a tabela frames × referências (estado dos frames após cada referência, falta ou acerto,
página que saiu, escrita em disco, bits R e M e o ponteiro do Clock), a explicação do passo atual com os
valores que o algoritmo comparou e as métricas até aquele passo. Passar o mouse sobre uma célula mostra
página, carga, último acesso, contador de acessos e bits R e M do frame. Ao ligar **Comparar**, o lado B
começa com o mesmo algoritmo e um frame a mais; no `belady.trace` com FIFO e 3 frames, um aviso indica
a anomalia de Belady.

## Estrutura do projeto

```
src/main/java/br/ufc/so/paginacao/
  Principal     ponto de entrada do pager
  entrada/      leitura dos argumentos e do .trace
  nucleo/       Simulador, Frame, Referencia, Passo, Resultado
  algoritmos/   um algoritmo de substituição por classe
  saida/        resumo e modo verbose
  visual/       simulação visual (Swing)
src/test/java/br/ufc/so/paginacao/   testes JUnit 5
traces/         traços do enunciado
```
