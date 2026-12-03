# Board Kanban — Trabalho 2 (Prof. Yuri Lenon)

**Apresentação:** junto com o Trabalho 1 (cerca de 5 minutos).

Fluxo: **Backlog → A fazer → Em andamento → Revisão → Concluído**.
Para mover um cartão, recorte a linha da tabela de origem e cole na tabela de destino.
Um cartão só entra em **A fazer** quando todas as suas dependências estão em **Concluído** e as
ADRs de que ele depende estão aceitas.

**Pendências:** ADR-0007 proposta; hipóteses H02, H03 e H05 em `architecture.md` §1.2, confirmadas nos cartões que as
implementam.

## Backlog

| ID | Título | Dependências | Responsável | Critério de pronto |
|---|---|---|---|---|
| Y-11 | Roteiro da apresentação | Y-10 | — | Roteiro de cerca de 5 minutos: execução do teste e explicação da melhora. |

## A fazer

| ID | Título | Dependências | Responsável | Critério de pronto |
|---|---|---|---|---|
| Y-10 | Revisão do código | Y-09 | — | Código revisado pela equipe; verificação da ADR-0003 sem resultados. |

## Em andamento

| ID | Título | Dependências | Responsável | Critério de pronto |
|---|---|---|---|---|

## Revisão

| ID | Título | Dependências | Responsável | Critério de pronto |
|---|---|---|---|---|

## Concluído

| ID | Título | Dependências | Responsável | Critério de pronto |
|---|---|---|---|---|
| Y-00 | Documentação inicial (board, arquitetura, ADRs) | — | Marcos | Documentos em `docs/`; ADRs aceitas pela equipe. |
| Y-01 | Estrutura do repositório e `Makefile` | Y-00 | Marcos | Cópia em Java removida; `make` compila os quatro executáveis, `make test` executa `tests/` com `teste.h`, `make clean` limpa. |
| Y-02 | Testes dos oráculos do simulador | Y-01 | Marcos | Oráculos do simulador em Java (sessão, Next Fit, `defrag`, erro sem espaço) traduzidos para C, com verificação dos bytes da área, e falhando. |
| Y-03 | Área de memória normal e Huge Pages | Y-01, ADR-0005 | Marcos | `area_normal.c` e `area_huge.c` com a interface `area.h`; `simulador` e `simulador_huge` compilam; falha com mensagem quando não há Huge Pages reservadas. |
| Y-04 | Blocos, `init` e algoritmos de alocação | Y-02, Y-03 | Marcos | `init` e First, Best, Worst e Next Fit com desempate, ids, ponteiro e erro sem espaço (`teste_alocacao`); `alloc` preenche a área. Os oráculos que dependem de liberação passam a partir de Y-05. |
| Y-05 | Liberação e coalescência | Y-04 | Marcos | `freeid` e `freeaddr` com erros e coalescência; bloco liberado zerado (`teste_liberacao`); oráculos de Next Fit e de erro sem espaço passando, exceto a saída do `stats`. |
| Y-06 | `defrag` INIT, END e OPT | Y-05 | Marcos | Tabela de `defrag` do enunciado do Trinta reproduzida; bytes movidos com `memmove` sem sobrescrever blocos ainda não movidos (`teste_desfragmentacao`). |
| Y-08 | Teste de desempenho | Y-07, ADR-0006 | Marcos | `teste_desempenho` e `teste_desempenho_huge`; `make desempenho` imprime os dois tempos e estatísticas finais iguais; Huge Pages mais rápidas nas medições (ADR-0007). |
| Y-07 | `show`, `stats` e linha de comando | Y-06 | Marcos | Sessão de exemplo idêntica ao enunciado do Trinta nos dois executáveis; roteiros executam; mapa só até 256 bytes; os seis roteiros dão saída idêntica à do simulador em Java nos dois executáveis. |
| Y-09 | README | Y-08 | Marcos | Qualquer pessoa reserva Huge Pages, compila, executa o simulador e o teste seguindo só o README. |
