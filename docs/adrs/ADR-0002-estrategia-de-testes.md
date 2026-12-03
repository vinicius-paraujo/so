# ADR-0002 — Estratégia de testes

- **Status:** Aceita
- **Data:** 2026-12-03
- **Relacionada a:** [ADR-0001](ADR-0001-fidelidade-ao-material.md)

## 1. Contexto

O simulador do Trinta já tem um conjunto de casos validados (exemplo de sessão, tabela do Next Fit,
tabela do `defrag`, erro sem espaço). A reescrita em C precisa reproduzi-los, e a troca da forma de
obter a memória não pode alterar nenhum resultado.

## 2. Decisão

1. Mesma organização do Trabalho 1: diretório `tests/` separado de `src/`, sem framework, com a macro
   `VERIFICA` e o resumo de `tests/teste.h`.
2. `make` compila o trabalho; `make test` compila e executa os testes; `make clean` limpa.
3. Os casos do simulador em Java são traduzidos para C como oráculos.
4. Os testes do núcleo rodam com páginas normais e, quando houver Huge Pages reservadas, também com
   Huge Pages, verificando que o resultado é idêntico.
5. O teste de desempenho é um programa à parte (ADR-0006), não um teste de corretude: ele mede, mas
   não falha por tempo.

## 3. Alternativas consideradas

| Alternativa | Motivo da rejeição |
|---|---|
| Framework (Check, Criterion, Unity) | Dependência extra para poucos casos; diverge do Trabalho 1. |
| Comparar a saída da versão em C com a do Java por script | Exige a JVM para testar; os oráculos já existem como casos. |

## 4. Consequências

- Nenhuma dependência além de `gcc` e `make`.
- Os testes com Huge Pages dependem da configuração do sistema e são pulados, com aviso, quando ela
  falta.
