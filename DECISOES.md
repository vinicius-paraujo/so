# Decisões de implementação — Simulador de Alocação de Memória

## 1. Organização do programa

Dividimos o programa em três camadas para que as regras de alocação existam em um único lugar. O
pacote `nucleo` contém a memória simulada e os algoritmos, sem ler nem imprimir nada. O pacote
`comandos` traduz uma linha de texto, como `alloc 8 next`, na chamada correspondente ao núcleo. Por
cima deles ficam as interfaces: `cli`, a linha de comando, e `visual`, a simulação passo a passo. Como
as duas interfaces usam o mesmo interpretador, um roteiro sempre termina no mesmo estado em ambas.

| Pacote | Classes principais | Responsabilidade |
|---|---|---|
| `nucleo` | `Memoria`, `Bloco`, `Relato`, `Algoritmo`, `OpcaoDesfragmentacao` | Memória, algoritmos, liberação, desfragmentação e estatísticas |
| `comandos` | `InterpretadorComandos`, `Execucao` | Conversão de texto em operação do núcleo |
| `cli` | `Principal`, `Cli` | Sessão interativa e execução de roteiros |
| `visual` | `PainelSimulacao`, `SimulacaoPassoAPasso`, `MapaMemoria` | Simulação visual |

## 2. A estrutura de controle do bloco

Cada área contígua da memória é um objeto `Bloco`. A mesma classe representa áreas ocupadas e
buracos, o que simplifica a lista descrita na próxima seção.

| Campo | Tipo | Significado |
|---|---|---|
| `inicio` | `int` | Endereço do primeiro byte |
| `tamanho` | `int` | Quantidade de bytes |
| `livre` | `boolean` | Verdadeiro quando a área é um buraco |
| `id` | `int` | Identificador do bloco alocado; 0 nos buracos |

Não guardamos o endereço final, porque ele é sempre `inicio + tamanho`. Também não há campo de
tamanho usado, já que o enunciado exclui alinhamento e fragmentação interna. Os campos só mudam dentro
do pacote `nucleo`, de modo que nenhuma tela altera a memória por fora do alocador.

## 3. A memória como lista ordenada

A classe `Memoria` guarda todos os blocos, ocupados e livres, em uma única lista ordenada por
endereço que cobre a memória inteira. É a representação apresentada nos slides e em Maziero (seção
16.2), que descreve as áreas "mantidas em uma ou mais listas duplamente encadeadas". Mantemos tudo
na mesma lista porque, assim, os vizinhos de um bloco liberado são o elemento anterior e o seguinte,
o que torna a coalescência direta, e o `show` desenha o mapa em uma única passada.

A memória guarda ainda o próximo id, que começa em 1 e só cresce, e o ponteiro do Next Fit. Todas as
operações preservam três garantias: não há dois buracos vizinhos, cada id aparece em no máximo um
bloco e uma operação que falha não altera nada.

## 4. Algoritmos de alocação

Cada algoritmo é um método da `Memoria` que apenas escolhe o buraco. O restante é comum aos quatro:
o bloco ocupa o início do buraco, a sobra vira um novo buraco, o bloco recebe o próximo id e o
ponteiro do Next Fit vai para o fim dele. Se nenhum buraco serve, nada muda e a operação devolve
`Erro: sem espaço contíguo para N bytes (livre total: X, maior buraco: Y)`. Preferimos métodos a
classes separadas porque cada regra tem poucas linhas e opera diretamente sobre a lista.

- **First Fit** escolhe o primeiro buraco, em ordem de endereço, que comporta o pedido.
- **Best Fit** escolhe o menor buraco que comporta o pedido. Como percorremos em ordem de endereço e
  só trocamos de candidato diante de um buraco estritamente menor, o empate fica com o menor endereço.
- **Worst Fit** escolhe o maior buraco, com o mesmo desempate.
- **Next Fit** começa no buraco que contém o ponteiro, segue em ordem de endereço e, ao chegar ao fim
  da memória, volta ao endereço 0.

O slide e Maziero (seção 16.3.1) fazem o Next Fit partir da última área "alocada ou liberada",
enquanto o enunciado determina que liberações e falhas não movem o ponteiro. Seguimos o enunciado.

## 5. Liberação e coalescência

`freeid` localiza o bloco pelo id e `freeaddr`, pelo endereço inicial; se nenhum corresponder, a
operação devolve um erro. Liberar marca a área como livre e a une aos vizinhos que também estiverem
livres, pois buracos adjacentes contariam como fragmentos separados nas estatísticas. O ponteiro do
Next Fit não se move.

## 6. Desfragmentação

As três opções do enunciado são casos de uma mesma operação. Tomamos os blocos em ordem de endereço,
colamos os `k` primeiros no início da memória e os demais no fim, deixando um único buraco entre os
grupos. Com `k` igual ao número de blocos obtemos `END`; com `k = 0`, `INIT`. A opção `OPT` testa
todos os `k`, soma os tamanhos dos blocos que mudariam de lugar e fica com o menor custo, desempatando
pelo maior `k`. Assim, uma única rotina atende as três opções.

Maziero (seção 16.3.2, figura 16.4) trata a compactação como um problema de otimização combinatória;
o `OPT` resolve esse problema entre as soluções com um único buraco. Ao final, o ponteiro do Next Fit
volta a 0 e o comando informa `Blocos movidos: X | Memória deslocada: Y B`.

## 7. O relato de cada operação

A simulação visual precisa mostrar quais buracos o algoritmo examinou, informação que só existe
durante a busca. Por isso, toda operação devolve um `Relato`, preenchido pelo próprio algoritmo, com
o sucesso ou o erro, o bloco afetado, os buracos examinados e o escolhido, os buracos unidos e os
blocos movidos. A linha de comando usa apenas o texto do resultado, e a simulação usa o relato para
destacar as mudanças e explicar o passo.

## 8. Simulação visual

O botão Voltar precisa restaurar exatamente o estado anterior, inclusive ids e ponteiro. Por isso, a
`SimulacaoPassoAPasso` guarda uma cópia completa da memória antes do primeiro comando e depois de cada
um: Voltar restaura a cópia anterior e Reiniciar, a primeira. Descartamos desfazer pela operação
inversa, porque liberar um bloco não devolve o id consumido nem o ponteiro, e a coalescência e a
desfragmentação não têm inversa simples. Com memórias pequenas, o custo das cópias é desprezível.

No `PainelSimulacao`, toda ação do usuário (botão, tecla ou temporizador) só avança ou volta a
simulação e, em seguida, um único método redesenha a tela a partir do estado atual. O `MapaMemoria`
desenha os blocos em proporção ao endereço e usa o relato para os destaques. Como acréscimo, a
`SimulacaoComparativa` executa o roteiro com os quatro algoritmos e mostra os mapas lado a lado.

## 9. Padrões de projeto

| Padrão | Onde aparece | Motivo |
|---|---|---|
| Camadas | `nucleo`, `comandos`, `cli`, `visual` | Regras em um só lugar, comuns às duas interfaces |
| Memento | `SimulacaoPassoAPasso` e `Memoria.copia()` | Voltar e Reiniciar exatos, com ids e ponteiro |
| Objeto de resultado | `Relato` e `Execucao` | O núcleo informa o que fez sem imprimir |
| Observer | Ouvintes do Swing em `PainelSimulacao` | Eventos alteram a simulação; a tela reflete o estado |

## 10. Pontos que o enunciado não define

- O exemplo de sessão termina com `show` e inclui as estatísticas; por isso o `show` imprime mapa,
  blocos ativos e estatísticas, e o `stats` imprime só as estatísticas.
- O mapa reserva um caractere por byte. Ids de 10 a 35 aparecem como letras de A a Z e os maiores
  como `*`; a linha de blocos ativos sempre mostra o id completo.
- O enunciado não diz se alocações de outros algoritmos movem o ponteiro do Next Fit. Seguimos a
  definição literal: toda alocação bem-sucedida o move.
- Todas as mensagens de erro começam por `Erro:`, e nenhum erro altera a memória.
