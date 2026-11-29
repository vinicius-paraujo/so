# Decisões de implementação — Simulador de Paginação

## 1. Organização do programa

Separamos a simulação da entrada e da saída para que a linha de comando e a simulação visual usem
exatamente o mesmo código. Os pacotes `nucleo` e `algoritmos` apenas simulam; `entrada` lê os
argumentos e o `.trace`, e `saida` formata o resultado. A interface visual não simula: ela chama o
mesmo `Simulador.simula` da linha de comando e só percorre os passos devolvidos, por isso as duas
nunca divergem.

| Pacote | Classes principais | Responsabilidade |
|---|---|---|
| `nucleo` | `Simulador`, `Frame`, `EstadoFrame`, `Referencia`, `Passo`, `Resultado` | Laço da simulação e métricas |
| `algoritmos` | `AlgoritmoSubstituicao`, `Escolha`, `Algoritmos` e as sete classes | Escolha da vítima |
| `entrada` | `LeitorArgumentos`, `LeitorTrace`, `ErroDeEntrada` | Argumentos e traço |
| `saida` | `FormatadorSaida` | Resumo e `--verbose` |
| `visual` | `PainelSimulacao`, `SimulacaoPassoAPasso`, `TabelaPassos`, `DescricaoPasso` | Simulação visual |

## 2. A estrutura de controle do frame

Cada quadro da memória física é um objeto `Frame`, identificado pela sua posição no vetor do
simulador, que é o `frame_ids` da saída.

| Campo | Tipo | Significado |
|---|---|---|
| `pagina` | `Integer` | Página residente; `null` quando o frame está vazio |
| `cargaEm` | `int` | Referência em que a página foi carregada |
| `ultimoAcesso` | `int` | Última referência à página |
| `contadorAcessos` | `int` | Acessos desde a carga |
| `bitR`, `bitM` | `boolean` | Bits de referência e de modificação |

O tempo é lógico: o número da referência no traço, a partir de 1. Guardamos os atributos no frame, e
não em uma tabela indexada pela página, porque o enunciado zera o contador quando a página sai. Como
carregar uma página reinicia todos os campos, uma página que volta nunca herda o histórico anterior.
Somente o `Simulador` altera o frame; os algoritmos apenas leem os campos, exceto Clock e NRU, que
zeram o bit R.

## 3. O laço da simulação

`Simulador.simula` cria os frames vazios e trata cada referência da mesma forma. Se a página está em
algum frame, há um acerto, e atualizamos o último acesso, o contador e o bit R, além do bit M quando
o acesso é escrita. Caso contrário, há uma falta: usamos o menor frame livre e, quando não há nenhum,
pedimos a vítima ao algoritmo, contamos uma evicção e, se a vítima tem M = 1, uma escrita em disco.
Ao final, o algoritmo é avisado de que a referência terminou e registramos um `Passo`.

Cada `Passo` guarda o estado de todos os frames antes e depois da referência, a página removida e,
no Clock, o ponteiro. Esse retrato basta para o `--verbose`, para a explicação de cada decisão na
visual e para voltar a qualquer passo sem refazer a simulação.

## 4. Algoritmos de substituição

Como o laço é igual para os sete algoritmos e só a escolha da vítima muda, usamos o padrão Strategy:
cada algoritmo implementa `AlgoritmoSubstituicao.escolheVitima`. Isso mantém métricas e escrita em
disco em um único lugar e permite que Clock e Ótimo guardem estado próprio, o ponteiro e as
referências futuras. O desempate do enunciado, remover a página residente há mais tempo, fica na
classe `Escolha` e vale para todos os algoritmos que podem empatar.

| Algoritmo | Vítima |
|---|---|
| FIFO | Menor `cargaEm` |
| LRU | Menor `ultimoAcesso` |
| Ótimo | Página cujo próximo acesso está mais distante; sem acesso futuro, tem prioridade |
| Clock | A partir do ponteiro, zera os R = 1 até achar R = 0; o ponteiro segue para o frame seguinte |
| NRU | Menor classe 2·R + M; os bits R são zerados a cada 4 referências |
| LFU | Menor `contadorAcessos` |
| MFU | Maior `contadorAcessos` |

A zeragem periódica do NRU entra pelo método `aposReferencia`, para que a regra fique na classe do
NRU e não no laço. O ponteiro do Clock começa no frame 0 e só se move em evicções; por isso
`Algoritmos.cria` gera uma instância nova a cada simulação.

## 5. Entrada e saída

`LeitorArgumentos` e `LeitorTrace` lançam `ErroDeEntrada` com a mensagem pronta, incluindo
`arquivo:linha` para linhas inválidas do traço. O `Principal` converte esse erro em `Erro: …` na
saída de erro, com código 2. `FormatadorSaida` monta o resumo e o `--verbose` com os rótulos do
enunciado e usa `Locale.ROOT` para que a taxa saia como `60.00%` em qualquer idioma do sistema.

## 6. Simulação visual

A `SimulacaoPassoAPasso` guarda o `Resultado` e a posição atual. Avançar, voltar, reiniciar e ir ao
fim só mudam essa posição, e como cada `Passo` já traz o estado completo, voltar é exato sem cópias.
No `PainelSimulacao`, toda ação do usuário altera a simulação e chama um único método que redesenha a
tela (Observer). A `TabelaPassos` desenha a tabela frames × referências no formato dos slides, e a
`DescricaoPasso` explica cada decisão com os valores que o algoritmo comparou. O modo comparação roda
uma segunda simulação sobre o mesmo traço e avisa quando o lado com mais frames tem mais faltas.

## 7. Padrões de projeto

| Padrão | Onde aparece | Motivo |
|---|---|---|
| Strategy | `AlgoritmoSubstituicao` e as sete classes | Um laço para todos; cada regra isolada com seu estado |
| Fábrica simples | `Algoritmos.cria` | Valor de `--algo` vira uma instância nova |
| Objeto de resultado | `Passo` e `Resultado` | O núcleo informa o que fez sem imprimir |
| Retrato imutável | `EstadoFrame` em cada `Passo` | Verbose, explicação e navegação sem simular de novo |
| Observer | Ouvintes do Swing em `PainelSimulacao` | Eventos alteram a simulação; a tela reflete o estado |

## 8. Pontos que o enunciado não define

- O verbose mostra o tipo de acesso (`ref=7R`) e, na evicção de página com M = 1, termina em
  `(remove P, escrita em disco)`.
- `Algoritmo:` mostra `FIFO`, `LRU`, `OPT`, `CLOCK`, `NRU`, `LFU` ou `MFU`.
- Frames nunca ocupados aparecem como `.` no conjunto residente final.
- O NRU zera os bits R depois da 4ª, 8ª, 12ª… referência, inclusive o da página que acabou de entrar,
  pois é a interpretação que reproduz os valores de referência.
- No `.trace`, a letra pode vir colada ou separada e em minúscula; `#` inicia comentário apenas no
  começo da linha. As opções da linha de comando aceitam qualquer ordem.

## 9. Resultados

Faltas de página, todas conferidas pela suíte de testes:

| Traço | Frames | FIFO | LRU | Ótimo | Clock | NRU | LFU | MFU |
|---|---|---|---|---|---|---|---|---|
| `silberschatz2001` | 3 | 15 | 12 | 9 | 14 | 10 | 13 | 15 |
| `silberschatz2001` | 4 | 10 | 8 | 8 | 9 | 9 | 9 | 12 |
| `belady` | 3 | 9 | 10 | 7 | 9 | 10 | 10 | 9 |
| `belady` | 4 | 10 | 8 | 6 | 10 | 6 | 8 | 10 |

## 10. Anomalia de Belady

Executamos os sete algoritmos nos dois traços com 3 e 4 frames. No `silberschatz2001.trace`, todos
têm menos faltas com 4 frames. No `belady.trace`, **FIFO, Clock e MFU** passam de 9 para 10 faltas ao
ganhar um frame, ou seja, apresentam a anomalia; LRU, Ótimo, NRU e LFU não.

No FIFO, a causa aparece nos passos 5 a 9:

| Passo | Ref. | 3 frames | 4 frames |
|---|---|---|---|
| 5 | 1 | falta, sai 2 | acerto |
| 6 | 2 | falta, sai 3 | acerto |
| 7 | 5 | falta, sai 4 | falta, sai 1 |
| 8 | 1 | acerto | falta, sai 2 |
| 9 | 2 | acerto | falta, sai 3 |

Com 3 frames, as páginas 1 e 2 são removidas e recarregadas nos passos 5 e 6 e passam a ter carga
recente. Com 4 frames, esses passos são acertos, que o FIFO ignora; 1 e 2 continuam sendo as cargas
mais antigas e saem logo antes de serem usadas. A partir daí, o conjunto com 3 frames, {1, 2, 5}, não
está contido no conjunto com 4 frames, {2, 3, 4, 5}.

O Clock repete as vítimas do FIFO nesse traço: na evicção do passo 7, todas as páginas têm R = 1, o
ponteiro dá uma volta completa zerando os bits e remove a página carregada há mais tempo, de modo que
o R dado a 1 e 2 pelos acertos não as protege. O MFU também repete o FIFO, porque com 4 frames os
acertos deixam 1 e 2 com o maior contador, e com 3 frames todos os contadores empatam e o desempate
pela carga mais antiga dá a ordem do FIFO.

LRU e Ótimo não apresentam a anomalia em nenhum traço porque são algoritmos de pilha (Maziero, seção
17.6): com n frames, o conjunto residente é sempre subconjunto do conjunto com n + 1 frames, então
toda referência que acerta com n frames também acerta com n + 1. NRU e LFU não apresentaram a anomalia
nesses traços, mas, como não são algoritmos de pilha, não há garantia de que ela não ocorra em outros.
