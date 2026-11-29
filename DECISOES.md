# Decisões de implementação

## Pacotes

```
(raiz)       Principal
entrada      LeitorArgumentos, Argumentos, LeitorTrace, ErroDeEntrada
nucleo       Simulador, Frame, EstadoFrame, Referencia, Passo, Resultado
algoritmos   AlgoritmoSubstituicao, Algoritmos, Escolha,
             FIFO, LRU, Otimo, Clock, NRU, LFU, MFU
saida        FormatadorSaida
visual       PrincipalVisual, PainelSimulacao, SimulacaoPassoAPasso, TabelaPassos,
             DescricaoPasso, Legenda, ReceptorDeTraco, Tema, Botao
```

`nucleo` e `algoritmos` não fazem entrada nem saída. `Principal` (linha de comando) e `visual` leem a
entrada com `entrada` e chamam o mesmo `Simulador.simula`; a visual não simula, só percorre os passos
que ele devolve, então as duas interfaces nunca divergem.

## Frame

Estrutura de controle de cada quadro da memória física. O frame é identificado pela posição no vetor
`Frame[]` do simulador (o `frame_ids` da saída).

| Campo | Tipo | |
|---|---|---|
| `pagina` | `Integer` | página residente; `null` = frame vazio |
| `cargaEm` | `int` | referência em que a página foi carregada |
| `ultimoAcesso` | `int` | última referência à página |
| `contadorAcessos` | `int` | acessos desde a carga |
| `bitR` | `boolean` | referência |
| `bitM` | `boolean` | modificação |

O tempo é lógico: o número da referência no traço, a partir de 1. Os atributos ficam no frame, e não
numa tabela indexada pela página, porque o enunciado zera o contador quando a página sai: `carrega`
reinicia todos os campos, então uma página que volta nunca herda o histórico, sem código específico
para isso. Também não é preciso um limite para os números de página.

Só o `Simulador` altera o frame (`carrega` e `registraAcesso` são visíveis apenas em `nucleo`). Os
algoritmos leem os campos e, no máximo, chamam `zeraBitR()` (Clock e NRU).

## Registros

| Record | Campos |
|---|---|
| `Referencia` | `pagina`, `escrita` (`true` para `W`) |
| `EstadoFrame` | os seis campos do `Frame`, imutável |
| `Passo` | `numero`, `referencia`, `acerto`, `frame` (acessado ou carregado), `antes` e `depois` (`List<EstadoFrame>`), `paginaRemovida` (`null` sem evicção), `escreveuEmDisco`, `ponteiroAntes` e `ponteiroDepois` (Clock; `null` nos demais) |
| `Resultado` | `algoritmo`, `numeroFrames`, `referencias`, `faltasDePagina`, `eviccoes`, `escritasEmDisco`, `framesFinais`, `passos` |

O `Passo` guarda o estado completo antes e depois da referência. Isso basta para o `--verbose`, para a
explicação de cada decisão na visual e para voltar a qualquer passo sem refazer a simulação.

## Simulador

`Simulador.simula(algoritmo, numeroFrames, referencias)` cria os frames vazios e, para cada referência
`i`:

1. guarda o estado dos frames (`antes`);
2. se a página está em algum frame, é acerto: `registraAcesso(i, escrita)` (último acesso, contador,
   R = 1 e, se escrita, M = 1);
3. senão, é falta: usa o menor frame livre; sem frame livre, pergunta a vítima ao algoritmo, conta uma
   evicção e, se a vítima tem M = 1, uma escrita em disco; então `carrega(pagina, i, escrita)`;
4. chama `algoritmo.aposReferencia(frames, i)`;
5. registra o `Passo`.

Como a vítima só é escolhida com todos os frames ocupados, evicções = faltas − frames sempre que há
mais faltas que frames. Páginas modificadas ainda residentes no fim não contam como escrita.

## Algoritmos de substituição

```java
interface AlgoritmoSubstituicao {
    String nome();                                     // "FIFO", "LRU", "OPT"...
    int escolheVitima(Frame[] frames, int instante);   // índice do frame da vítima
    default void aposReferencia(Frame[] frames, int instante) { }
    default Integer ponteiro() { return null; }
}
```

`Escolha.menor(frames, criterio)` e `Escolha.maior(frames, criterio)` escolhem o frame pelo critério
e, no empate, o de menor `cargaEm`. O desempate do enunciado ("remove-se a página residente há mais
tempo") fica escrito uma vez só e vale para todos os algoritmos que podem empatar.

| Classe | Vítima | Estado próprio |
|---|---|---|
| `FIFO` | `menor(cargaEm)` | — |
| `LRU` | `menor(ultimoAcesso)` | — |
| `Otimo` | `maior(proximoAcesso)`; sem acesso futuro vale `Integer.MAX_VALUE`, por isso tem prioridade | as referências do traço |
| `Clock` | a partir do ponteiro, zera os R = 1 e avança até achar R = 0; o ponteiro passa para o frame seguinte | `ponteiro`, começa em 0 |
| `NRU` | `menor(2·R + M)`; em `aposReferencia`, zera o R de todos os frames quando `instante % 4 == 0` | — |
| `LFU` | `menor(contadorAcessos)` | — |
| `MFU` | `maior(contadorAcessos)` | — |

`Algoritmos.cria(nome, referencias)` converte o valor de `--algo` em uma instância nova a cada
simulação, para que o ponteiro do Clock sempre comece no frame 0.

Strategy porque o laço é igual para os sete e só a escolha da vítima muda: métricas, escrita em disco
e passos ficam em um lugar só, e cada regra é uma classe pequena. Dois algoritmos têm estado que não é
do frame (o ponteiro do Clock e as referências futuras do Ótimo), o que um método solto não guardaria.
A zeragem periódica do NRU entra pelo gancho `aposReferencia`, e não como um `if (nru)` no laço: a
regra fica na classe do NRU. O ponteiro só se move dentro de `escolheVitima`, ou seja, só em evicções.

## Entrada e saída

`LeitorArgumentos.le(args)` devolve `Argumentos(algoritmo, frames, trace, verbose)`.
`LeitorTrace.le(caminho)` devolve a `List<Referencia>`; cada linha útil precisa casar com
`(\d+)\s*([RrWw])?`. Os dois lançam `ErroDeEntrada` (exceção verificada) com a mensagem pronta,
incluindo `arquivo:linha` para linhas inválidas.

`Principal.executa(args, saida, erro)` lê os argumentos, lê o traço, simula e imprime; um
`ErroDeEntrada` vira `Erro: …` em `stderr` e código 2. O `main` só chama `System.exit(executa(...))`,
o que permite testar os códigos de saída sem encerrar a JVM.

`FormatadorSaida.resumo(resultado)` e `verbose(resultado)` montam os textos com os rótulos do
enunciado. A taxa usa `Locale.ROOT` para sair `60.00%` em qualquer idioma do sistema. No resumo, os
valores ficam em colunas de 4 caracteres (alargadas para páginas com mais dígitos); no verbose, as
páginas dentro dos colchetes são alinhadas pela maior.

## Simulação visual

`SimulacaoPassoAPasso` guarda o `Resultado` e uma posição de 0 (antes da primeira referência) até o
total. Avançar, voltar, reiniciar, ir ao fim e saltar só mudam a posição; as métricas parciais são
contadas nos passos até ela. Como cada `Passo` já traz o estado completo, voltar é exato sem guardar
cópias nem desfazer operações.

`PainelSimulacao` é a tela. Botões, atalhos, temporizador da reprodução, clique na tabela e caixas de
opção só alteram a simulação e chamam `atualiza`, que redesenha tudo a partir dela (Observer, pelos
ouvintes do Swing). Trocar algoritmo ou frames chama `Simulador.simula` de novo e mantém a posição. Os
atalhos ficam no mapa `WHEN_IN_FOCUSED_WINDOW` do painel; nenhum outro componente recebe foco, para
que setas e espaço sempre cheguem a eles, e por isso o próprio painel é focável.

`TabelaPassos` desenha a tabela frames × referências a partir dos `Passo`: colunas processadas com o
estado `depois`, a atual destacada, as futuras só com a referência. `celulaEm(x, y)` converte a posição
do mouse em célula, usada no clique (salto) e na dica (atributos do `EstadoFrame`). As colunas ocupam a
largura disponível e, em traços longos, a tabela rola até o passo atual com os rótulos das linhas fixos.
A animação só acontece ao avançar exatamente um passo: um temporizador interpola a página removida até
a linha "Saiu" e a entrada da nova; qualquer outro movimento chama `interrompeAnimacao`. O estado
mostrado é sempre o do `Passo`, então a animação não afeta voltar nem reiniciar.

`DescricaoPasso.descreve(resultado, passo)` gera a explicação a partir de `passo.antes()`, com os
valores que o algoritmo comparou. Usa os mesmos métodos das classes (`Otimo.proximoAcesso`,
`NRU.classe`, `NRU.zeraNoInstante`); no Clock, refaz o caminho do ponteiro a partir de `ponteiroAntes`
e dos bits R anteriores.

No modo comparação, o painel mantém uma segunda `SimulacaoPassoAPasso` (lado B) sobre as mesmas
referências e a leva para a posição do lado A após cada movimento. O aviso de anomalia aparece quando
os dois lados usam o mesmo algoritmo e o lado com mais frames tem mais faltas no total.

| Classe | |
|---|---|
| `PrincipalVisual` | abre a janela; aceita os mesmos argumentos do `pager` |
| `Legenda` | marcações da tabela, desenhadas com as mesmas cores e símbolos |
| `ReceptorDeTraco` | `TransferHandler` que abre o arquivo arrastado pelo mesmo caminho do seletor |
| `Tema`, `Botao` | cores, fontes e botão próprios, para a janela não depender do tema do sistema |

## Padrões

| Padrão | Onde | Por quê |
|---|---|---|
| Strategy | `AlgoritmoSubstituicao` e as sete classes | um laço para todos; cada regra isolada e com seu estado |
| Fábrica simples | `Algoritmos.cria` | nome de `--algo` → instância nova |
| Objeto de resultado | `Passo`, `Resultado` | o núcleo informa o que fez sem imprimir; CLI e visual usam o que precisam |
| Retrato imutável | `EstadoFrame` em cada `Passo` | verbose, explicação e navegação sem resimular |
| Observer | ouvintes do Swing em `PainelSimulacao` | eventos só mudam a simulação; `atualiza` reflete o estado |

## Comportamentos escolhidos

- O verbose mostra o tipo de acesso na referência (`ref=7R`, `ref=1W`); o restante da linha segue o
  exemplo do enunciado. Na evicção de página com M = 1, a linha termina em `(remove P, escrita em disco)`.
- `Algoritmo:` mostra `FIFO`, `LRU`, `OPT`, `CLOCK`, `NRU`, `LFU` ou `MFU`.
- No conjunto residente final, frames nunca ocupados aparecem como `.`.
- O NRU zera os bits R depois de processar a 4ª, 8ª, 12ª… referência, inclusive o da página que acabou
  de entrar; é a interpretação que reproduz os valores de referência.
- No `.trace`, a letra pode vir colada ou separada do número e em minúscula; `#` só inicia comentário no
  começo da linha; um arquivo sem nenhuma referência é erro.
- Opções de linha de comando em qualquer ordem e `--algo` sem distinção de maiúsculas; opção repetida,
  desconhecida ou sem valor é erro.

## Resultados

Faltas de página (todos reproduzidos pela suíte de testes, junto com os valores do enunciado):

| Traço | Frames | FIFO | LRU | Ótimo | Clock | NRU | LFU | MFU |
|---|---|---|---|---|---|---|---|---|
| `silberschatz2001` | 3 | 15 | 12 | 9 | 14 | 10 | 13 | 15 |
| `silberschatz2001` | 4 | 10 | 8 | 8 | 9 | 9 | 9 | 12 |
| `belady` | 3 | 9 | 10 | 7 | 9 | 10 | 10 | 9 |
| `belady` | 4 | 10 | 8 | 6 | 10 | 6 | 8 | 10 |

`escritas.trace`, 3 frames (faltas / evicções / escritas em disco):

| FIFO | LRU | Ótimo | Clock | NRU | LFU | MFU |
|---|---|---|---|---|---|---|
| 6 / 3 / 3 | 9 / 6 / 3 | 6 / 3 / 3 | 8 / 5 / 3 | 9 / 6 / 2 | 8 / 5 / 2 | 6 / 3 / 3 |

## Anomalia de Belady

No `silberschatz2001.trace`, todos os algoritmos têm menos faltas com 4 frames. No `belady.trace`,
**FIFO, Clock e MFU** passam de 9 para 10 faltas ao ganhar um frame; LRU, Ótimo, NRU e LFU não.

FIFO, com o verbose dos dois casos:

| Passo | Ref. | 3 frames | 4 frames |
|---|---|---|---|
| 4 | 4 | `[4 2 3]` falta, sai 1 | `[1 2 3 4]` falta |
| 5 | 1 | `[4 1 3]` falta, sai 2 | acerto |
| 6 | 2 | `[4 1 2]` falta, sai 3 | acerto |
| 7 | 5 | `[5 1 2]` falta, sai 4 | `[5 2 3 4]` falta, sai 1 |
| 8 | 1 | acerto | `[5 1 3 4]` falta, sai 2 |
| 9 | 2 | acerto | `[5 1 2 4]` falta, sai 3 |

Com 3 frames, as páginas 1 e 2 são removidas e recarregadas nos passos 5 e 6, e ficam com carga
recente. Com 4 frames, os mesmos passos são acertos, e o FIFO ignora acertos: 1 e 2 continuam sendo as
cargas mais antigas e saem nos passos 7 e 8, logo antes de serem usadas. Depois do passo 7, o conjunto
com 3 frames, {1, 2, 5}, não está contido no conjunto com 4 frames, {2, 3, 4, 5}; daí em diante, os
4 frames erram em todas as referências.

O **Clock** escolhe as mesmas vítimas que o FIFO nesse traço. Em cada evicção, ou todas as páginas
têm R = 1 e o ponteiro dá uma volta completa zerando os bits, ou a página sob o ponteiro já tem R = 0;
nos dois casos sai a página sob o ponteiro, que é a carregada há mais tempo. Com 4 frames, o R = 1 que
os acertos dos passos 5 e 6 dão a 1 e 2 é zerado na volta completa do passo 7, antes da decisão, e não
as protege.

O **MFU** também repete o FIFO. Com 4 frames, os acertos dos passos 5 e 6 deixam 1 e 2 com contador 2,
o maior, e elas saem justamente antes de serem usadas. Com 3 frames não há acertos antes do passo 8,
todos os contadores valem 1 e o desempate pela carga mais antiga dá a ordem do FIFO.

**LRU e Ótimo** não apresentam a anomalia em nenhum traço. São algoritmos de pilha: com n frames, o
conjunto residente é sempre subconjunto do conjunto com n + 1 frames (o LRU mantém as n páginas usadas
mais recentemente; o Ótimo, as que serão usadas mais cedo). Toda referência que acerta com n frames
acerta com n + 1, então as faltas nunca aumentam.

**NRU e LFU** não apresentaram a anomalia nesses traços, mas não são algoritmos de pilha, então não
há garantia. No NRU com 4 frames, os acertos dos passos 5 e 6, depois da zeragem do passo 4, deixam 1 e
2 com R = 1; no passo 7 sai a 3, de classe 0, e 1 e 2 são acertos nos passos 8 e 9.
