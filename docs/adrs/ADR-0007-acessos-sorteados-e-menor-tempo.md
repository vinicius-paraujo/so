# ADR-0007 — Acessos sorteados e menor tempo de três execuções

- **Status:** Proposta
- **Data:** 2026-12-03
- **Substitui em parte:** [ADR-0006](ADR-0006-teste-de-desempenho.md), itens 3 e 4 da decisão

## 1. Contexto

A ADR-0006 previa percorrer os blocos alocados em ordem, com passo de 4096 bytes, como o
`hugetest.c`. Medido na máquina de desenvolvimento (Linux virtualizado), esse percurso deu tempos
praticamente iguais nas duas versões, com variação de até 20% entre execuções, ora a favor de uma
versão, ora da outra. O próprio `hugetest.c`, na mesma máquina, mostrou 6,8 s contra 5,4 s.

Em ordem crescente, o processador antecipa as traduções de endereço das páginas seguintes, e a falta
na TLB quase não pesa. A vantagem das Huge Pages aparece quando os acessos se espalham pela área: com
páginas de 4 KB, 200 MB são 51 mil páginas, muito mais que as entradas da TLB; com 2 MB, são 100.

## 2. Decisão

1. Depois de cada operação, o teste faz 15 000 escritas em páginas sorteadas dos blocos alocados
   (passo de 4096 bytes dentro do bloco), com um gerador próprio de semente fixa, separado do que
   sorteia as operações.
2. Cada versão executa a carga três vezes, refazendo o `init`, e imprime o menor tempo.
3. A carga tem 2000 operações; `make desempenho` completo, com compilação, leva cerca de 20 s.

## 3. Resultado medido

| Execução | 4 KB | 2 MB |
|---|---|---|
| 1 | 2,367 s | 2,176 s |
| 2 | 2,343 s | 2,115 s |

Com a carga de 4000 operações, as três rodadas deram de 16% a 21% de vantagem às Huge Pages, sempre
a favor delas. O ganho em Linux sem virtualização ainda não foi medido.

## 4. Alternativas consideradas

| Alternativa | Motivo da rejeição |
|---|---|
| Percurso sequencial, como o `hugetest.c` | Diferença dentro do ruído na máquina medida. |
| Uma única execução | O ruído inverteu o resultado em uma das medições. |
| Média das execuções | Uma execução atrasada por outro processo puxa a média; o menor tempo é o mais fiel ao programa. |

## 5. Consequências

- O resultado favorece Huge Pages de forma repetível na máquina medida.
- O padrão de acesso deixa de ser idêntico ao do `hugetest.c`; na apresentação, explicamos o porquê
  com a TLB (Maziero, §14.7.4).
