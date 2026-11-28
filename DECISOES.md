# Decisões de implementação

## Pacotes

```
nucleo     Memoria, Bloco, Relato, Algoritmo, OpcaoDesfragmentacao
comandos   InterpretadorComandos, Execucao
cli        Principal, Cli
visual     PrincipalVisual, PainelSimulacao, SimulacaoPassoAPasso, SimulacaoComparativa,
           MapaMemoria, PainelComparacao, DescricaoPasso, ReceptorDeRoteiro, Intervalo,
           Tema, Botao, Amostra
```

`cli` e `visual` dependem de `comandos`, que depende de `nucleo`; `nucleo` não depende de nenhum
outro pacote e não faz entrada nem saída. As duas interfaces executam comandos pelo mesmo
`InterpretadorComandos`, então as regras de alocação existem em um único lugar e um roteiro produz o
mesmo estado na linha de comando e na simulação visual.

## Bloco

Estrutura de controle de cada área da memória, alocada ou livre.

| Campo | Tipo | |
|---|---|---|
| `inicio` | `int` | endereço do primeiro byte |
| `tamanho` | `int` | bytes |
| `livre` | `boolean` | `true` para buraco |
| `id` | `int` | 1, 2, 3... nos alocados; 0 nos buracos |

O fim é calculado (`inicio + tamanho`). Não há campo de tamanho usado: sem alinhamento nem
fragmentação interna, usado = `tamanho`. Os campos são visíveis só no pacote `nucleo`; fora dele há
apenas leitura (`inicio()`, `tamanho()`, `estaLivre()`, `id()`).

## Memoria

| Campo | Tipo | |
|---|---|---|
| `tamanho` | `int` | 0 antes do primeiro `init` |
| `blocos` | `List<Bloco>` | alocados e buracos, ordenados por `inicio` |
| `proximoId` | `int` | começa em 1 e só cresce |
| `ponteiroNextFit` | `int` | endereço logo após o último bloco alocado |

A memória é uma lista única de áreas, livres e ocupadas, que cobre `[0, tamanho)` sem lacunas. Com
as duas juntas e ordenadas, os vizinhos de um bloco são `blocos.get(i - 1)` e `blocos.get(i + 1)`, que
é o que a coalescência precisa, e o `show` percorre a lista uma vez. Invariantes mantidos por todas as
operações: nunca há dois buracos vizinhos, ids são únicos e menores que `proximoId`, e uma operação
que falha não altera nenhum campo.

| Comando | Método | |
|---|---|---|
| `init` | `inicializa(tamanho)` | lista com um único buraco; `proximoId = 1`, ponteiro = 0 |
| `alloc` | `aloca(tamanho, algoritmo)` | ver abaixo |
| `freeid` / `freeaddr` | `liberaPorId(id)` / `liberaPorEndereco(endereco)` | localizam o bloco e chamam `libera` |
| `defrag` | `desfragmenta(opcao)` | ver abaixo |
| `show` / `stats` | `mostraMapa()` / `mostraEstatisticas()` | devolvem o texto; quem imprime é a CLI |
| — | `copia()` | cópia profunda (inclusive de cada `Bloco`), usada pelo histórico da visual |

**Alocação.** `aloca` escolhe o buraco chamando um método por algoritmo (`firstFit`, `bestFit`,
`worstFit`, `nextFit`) e depois faz a parte comum em `ocupaInicioDoBuraco`: o bloco ocupa o início do
buraco, a sobra vira um novo buraco logo depois, o bloco recebe `proximoId` e o ponteiro do Next Fit
vai para o fim dele. Os métodos percorrem os buracos em ordem crescente de endereço; `bestFit` e
`worstFit` só trocam de candidato quando acham um estritamente menor ou maior, o que dá o desempate
pelo menor endereço. O `nextFit` começa no primeiro buraco cujo fim passa do ponteiro e percorre a lista de forma circular.
Sem buraco que comporte, nada muda e o relato traz a mensagem
`Erro: sem espaço contíguo para N bytes (livre total: X, maior buraco: Y)`.

Os algoritmos são métodos de `Memoria` e não uma hierarquia Strategy: cada regra tem poucas linhas,
todas trabalham sobre a lista privada `blocos`, e com uma interface e quatro classes a regra de cada
algoritmo ficaria espalhada e a lista teria de ser exposta.

**Liberação.** `libera` marca o bloco como livre, zera o id e o une ao buraco anterior e ao seguinte,
quando existem. Não mexe no ponteiro.

**Desfragmentação.** As três opções são a mesma operação: com os blocos alocados `b1..bn` em ordem,
os `k` primeiros vão para o início e os demais para o fim, com um único buraco entre eles. `END` é
`k = n`, `INIT` é `k = 0`, e `OPT` usa `melhorK`, que testa cada `k` e fica com o que move menos bytes
(no empate, o maior `k`). `destinos(alocados, k)` calcula o endereço final de cada bloco; os que mudam
de endereço contam como movidos. O ponteiro volta a 0.

## Relato e Execucao

Toda operação de `Memoria` devolve um `Relato`. A busca pelo buraco só acontece dentro do método do
algoritmo, então é ali que se registra o que a visual precisa mostrar, sem refazer a busca.

| Campo | Usado em |
|---|---|
| `sucesso`, `mensagemErro` | todas |
| `blocoAfetado` | bloco alocado, ou liberado com o id que tinha |
| `buracosExaminados`, `buracoEscolhido` | `alloc` |
| `buracosUnidos` | liberação |
| `blocosMovidos`, `bytesMovidos` | `defrag` |

Os blocos no relato são cópias, porque os originais mudam nas operações seguintes.

`Execucao` (record) é o que o interpretador devolve por linha: o texto a imprimir e o `Relato`
(`null` em `show`, `stats` e erros de sintaxe).

## InterpretadorComandos

Separa a linha em palavras, valida quantidade e tipo dos argumentos e chama o método de `Memoria`.
Erros de sintaxe viram a exceção interna `ComandoInvalido`, convertida em mensagem antes de chegar ao
núcleo. Também decide o que não é passo (`ehIgnorada`: linha em branco ou `#`; `ehExibicao`: `show` e
`stats`, que a visual pula) e permite trocar a memória por um estado salvo (`restaura`), usado pelo
Voltar da visual.

`Cli` lê linhas do teclado (modo interativo) ou de um arquivo (roteiro, com cada comando ecoado) e
imprime `Execucao.saida()`. `Principal` escolhe o modo pelos argumentos e devolve o código de saída.

## Simulação visual

`SimulacaoPassoAPasso` executa o roteiro um comando por vez com um `InterpretadorComandos` próprio e
guarda duas listas: `estados` (cópia da memória antes do primeiro passo e depois de cada passo) e
`execucoes` (resultado de cada passo). Voltar remove o último item das duas e restaura uma cópia do
estado anterior; Reiniciar e o clique na lista usam `vaiPara`, que volta ou avança até o passo pedido.
É o padrão Memento: a tela salva e restaura o estado sem conhecer o interior de `Memoria`, e
`proximoId` e o ponteiro voltam junto porque fazem parte da cópia. Desfazer pela operação inversa não
devolveria o id consumido nem o ponteiro, e não existe inversa simples para coalescência e `defrag`.

`SimulacaoComparativa` cria quatro `SimulacaoPassoAPasso` a partir do mesmo roteiro, cada uma com o
algoritmo de todos os `alloc` trocado (`comAlgoritmo`), e as move juntas.

`PainelSimulacao` é a tela. Guarda a `SimulacaoPassoAPasso` (e a comparativa, quando ligada) e tem um
único método, `atualiza`, que redesenha tudo a partir dela; botões, lista, temporizador da reprodução,
teclas e caixas de opção só alteram a simulação e chamam `atualiza` (Observer, pelos ouvintes do
Swing). Os atalhos ficam no mapa `WHEN_IN_FOCUSED_WINDOW` do painel, e os componentes que consumiriam
setas, espaço e Home (lista, tabela, rolagens, divisores) têm essas teclas liberadas.

`MapaMemoria` recebe `Memoria`, comando e `Execucao` e desenha: posição proporcional ao endereço,
escala com passo 1, 2, 5, 10, 20... conforme a largura, destaques tirados do `Relato`. A animação de um
passo é calculada por `pecasDaTransicao(antes, depois, t)`, função pura que interpola posição,
tamanho e opacidade de cada bloco pelo id; o estado mostrado já é o novo desde o primeiro quadro,
então a animação nunca interfere no Voltar.

| Classe | |
|---|---|
| `DescricaoPasso` | frase do passo a partir do `Relato` |
| `PainelComparacao` | quatro `MapaMemoria` compactos |
| `ReceptorDeRoteiro` | `TransferHandler` que carrega o arquivo arrastado |
| `Intervalo` | converte `0,5` / `0.5` segundo em milissegundos |
| `Tema`, `Botao`, `Amostra` | cores, fontes, botão e ícones da legenda próprios, para a janela não depender do tema do sistema |

## Padrões

| Padrão | Onde | Por quê |
|---|---|---|
| Camadas | `nucleo` ← `comandos` ← `cli` / `visual` | regras em um só lugar para as duas interfaces |
| Memento | `SimulacaoPassoAPasso` + `Memoria.copia()` | Voltar e Reiniciar exatos, com ids e ponteiro |
| Objeto de resultado | `Relato`, `Execucao` | o núcleo informa o que fez sem imprimir; cada interface usa o que precisa |
| Observer | ouvintes do Swing em `PainelSimulacao` | eventos só mudam a simulação; `atualiza` reflete o estado |

## Comportamentos escolhidos

- `show` imprime mapa, blocos ativos e estatísticas; `stats`, só as estatísticas.
- Na linha de ids do mapa, cada byte tem um caractere: ids 1–9 como dígito, 10–35 como letra
  (A = 10 ... Z = 35), acima disso `*` (`Memoria.caractereDoId`).
- Toda alocação bem-sucedida move o ponteiro do Next Fit, qualquer que seja o algoritmo; liberações e
  falhas não movem.
- Todas as mensagens de erro seguem o formato `Erro: ...`, e nenhum erro altera a memória.
- `defrag` imprime `Blocos movidos: X | Memória deslocada: Y B`.
