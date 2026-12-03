# ADR-0001 — Fidelidade ao material

- **Status:** Aceita
- **Data:** 2026-12-03
- **Contexto da disciplina:** CK0234 — Sistemas Operacionais (UFC, 2026.2) — Trabalho 2 (aulas práticas), Prof. Yuri Lenon Barbosa Nogueira

## 1. Contexto

O enunciado pede que o simulador de alocação das aulas teóricas seja reescrito "usando Huge Pages" e
que um teste mostre o tempo normal e o tempo com Huge Pages. Em sala, o professor indicou que o trabalho
é simples e próximo do que entregamos ao Prof. Trinta. Há soluções mais elaboradas, como escrever um
alocador sobre páginas reais com cabeçalhos dentro da área, mas elas não são pedidas e ampliariam o
trabalho sem ganho na avaliação.

| Material | Autor | O que estabelece |
|---|---|---|
| `spec-trab2.pdf` | Yuri | O que entregar e como apresentar. |
| `hugetest.c` | Yuri | Como obter Huge Pages (`mmap` com `MAP_HUGETLB`), como compará-las com `malloc`, como medir (`clock_gettime(CLOCK_MONOTONIC)`) e como imprimir o resultado. |
| Atividade Prática — Alocação de Memória | Trinta | Comandos, algoritmos, mensagens e saídas do simulador. |
| Simulador entregue ao Trinta (Java) | Equipe | Estruturas e algoritmos já validados contra os exemplos do enunciado. |
| Maziero, §14.7.1 (p. 171) e §14.7.4 (p. 176–177) | — | Superpáginas e TLB. |

## 2. Decisão

1. O **enunciado do Yuri** é a especificação normativa.
2. O **`hugetest.c`** é o padrão de *como* obter e medir a memória: as mesmas chamadas, a mesma forma
   de medir e o mesmo formato de saída.
3. A **atividade do Trinta** define o comportamento do simulador; o simulador em Java serve de
   referência para as estruturas e os algoritmos, traduzidos para C.
4. Entre duas leituras possíveis do enunciado, prevalece a mais direta.

## 3. Alternativas consideradas

| Alternativa | Motivo da rejeição |
|---|---|
| Alocador real com cabeçalhos de controle dentro da área (estilo `malloc`) | Não pedido; muda o simulador em vez de reescrevê-lo. |
| Manter o simulador em Java com opções da JVM para páginas grandes | Afasta-se do `hugetest.c` e do Trabalho 1; a JVM esconde a obtenção da memória. |
| Reescrever também a simulação visual | Não pedida pelo enunciado do Yuri. |

## 4. Consequências

- Cada decisão é rastreável ao enunciado, ao `hugetest.c` ou ao trabalho do Trinta, o que facilita a
  arguição.
- O núcleo do simulador já está resolvido; o esforço fica na tradução para C e no teste.

## 5. Questões em aberto

1. ~~Uma ou duas versões (H01)~~ — **resolvida**: dois executáveis (ADR-0005).
