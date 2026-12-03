# ADR-0003 — Isolamento da documentação interna

- **Status:** Aceita
- **Data:** 2026-12-03

## 1. Contexto

A pasta `docs/` é instrumento interno da equipe e não é entregue. Referências a ela no código criariam
dependência de um material que o avaliador não terá.

## 2. Decisão

1. Nenhum arquivo fora de `docs/` menciona a documentação interna: nem `docs/`, nem ADRs, nem cartões,
   nem `architecture.md`.
2. Comentários somente onde o motivo não é óbvio; sem bloco de cabeçalho no início dos arquivos.
3. O `README.md` é autossuficiente e não contém detalhes da máquina de nenhum membro da equipe.
4. `docs/` pode citar o código; o sentido inverso é vedado.

## 3. Consequências

- O código entregue se explica sozinho.
- A rastreabilidade existe apenas no sentido `docs/ → código`.

## 4. Verificação

Antes da entrega, a busca abaixo, na raiz do projeto, não deve retornar resultados:

```bash
grep -rniE "docs/|\badrs?\b|adr-[0-9]|architecture\.md|board\.md|\bY-[0-9]+" --exclude-dir=docs --exclude-dir=.git --exclude-dir=build .
```
