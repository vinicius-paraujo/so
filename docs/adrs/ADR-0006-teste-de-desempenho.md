# ADR-0006 — Teste de desempenho

- **Status:** Aceita
- **Data:** 2026-12-03
- **Relacionada a:** [ADR-0005](ADR-0005-memoria-real-e-huge-pages.md)

## 1. Contexto

O enunciado pede "um teste" que imprima o tempo normal e o tempo com Huge Pages, e a apresentação é
executá-lo e mostrar a melhora. O `hugetest.c` mede um laço que escreve um byte a cada 4096 bytes de
uma área de 212 MB, repetido 5000 vezes. Esse padrão de acesso é o que mais favorece Huge Pages: cada
escrita cai em uma página de 4 KB diferente e erra na TLB, enquanto com 2 MB centenas de escritas
seguidas usam a mesma tradução.

## 2. Decisão

1. O teste também tem duas versões, `teste_desempenho` e `teste_desempenho_huge`, compiladas como os simuladores
   (ADR-0005). Cada uma executa a mesma carga e imprime o seu tempo. `make desempenho` executa as duas
   em sequência, e a saída fica:

   ```
   Tempo com páginas de 4 KB:  X s
   Tempo com Huge Pages (2 MB): Y s
   ```

2. A carga usa apenas operações do simulador sobre uma memória grande (da ordem de 200 MB, como no
   `hugetest.c`): uma sequência de `alloc` com os quatro algoritmos, `free` e `defrag`, gerada com
   semente fixa, idêntica nas duas execuções.
3. Para que a diferença apareça, a carga também percorre os blocos alocados com passo de 4096 bytes,
   como o `hugetest.c`.
4. A medição usa `clock_gettime(CLOCK_MONOTONIC)`, como o `hugetest.c`, e começa depois de a área ter
   sido tocada pela primeira vez, para medir o acesso, não a reserva.
5. Cada versão imprime também as estatísticas finais da memória; elas são iguais nas duas, mostrando
   que só a forma de obter a memória mudou.

## 3. Alternativas consideradas

| Alternativa | Motivo da rejeição |
|---|---|
| Medir com `time` no terminal duas execuções do simulador | Inclui a inicialização e a leitura de comandos; o enunciado pede que o próprio teste imprima os tempos. |
| Carga só de `alloc`/`free` sem percorrer os blocos | O custo fica na estrutura de controle, fora da área; a diferença seria pequena. |
| Usar o `hugetest.c` sem o simulador | Não atende "reescreva o simulador". |

## 4. Consequências

- A apresentação se resume a `make desempenho` e à leitura das três linhas.
- O resultado depende da máquina; o README orienta a reserva das Huge Pages antes da execução.

## 5. Questões em aberto

1. Tamanho da memória, número de operações e repetições: calibrados no cartão do teste para uma
   execução de poucos segundos.
