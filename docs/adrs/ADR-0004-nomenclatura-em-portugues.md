# ADR-0004 — Nomenclatura em português

- **Status:** Aceita
- **Data:** 2026-12-03

## 1. Contexto

O Trabalho 1 adotou identificadores em português, sem acentos, com funções em `PascalCase`
(`InsereFila`), tipos em maiúsculas (`FILA`) e campos em `PascalCase` (`Fila->Tamanho`). O simulador do
Trinta também usa nomes em português (`Memoria`, `Bloco`, `aloca`).

## 2. Decisão

1. Identificadores em português, sem acentos, no mesmo estilo do Trabalho 1: tipos em maiúsculas
   (`BLOCO`, `MEMORIA`), funções e campos em `PascalCase` (`AlocaBloco`, `Bloco->Inicio`).
2. Exceções: termos técnicos usados assim no material (`Huge Pages`, `First Fit`, `Best Fit`,
   `Worst Fit`, `Next Fit`, `defrag`), os comandos do enunciado (`init`, `alloc`, `freeid`...) e as
   APIs do sistema (`mmap`, `malloc`, `madvise`).
3. Comentários e mensagens em português; as mensagens do simulador são as do enunciado do Trinta.
4. Correspondência com o simulador em Java:

   | Java | C |
   |---|---|
   | `Bloco` (`inicio`, `tamanho`, `livre`, `id`) | `BLOCO` (`Inicio`, `Tamanho`, `Livre`, `Id`) |
   | `Memoria` | `MEMORIA` |
   | `aloca`, `liberaPorId`, `liberaPorEndereco`, `desfragmenta` | `Aloca`, `LiberaPorId`, `LiberaPorEndereco`, `Desfragmenta` |
   | `InterpretadorComandos` | `ExecutaComando` |

## 3. Consequências

- O código segue o padrão do Trabalho 1 e a correspondência com o Java fica registrada para a
  arguição.
