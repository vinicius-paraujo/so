package br.ufc.so.alocacao.comandos;

import br.ufc.so.alocacao.nucleo.Relato;

// Resultado de uma linha: o texto que a CLI imprime (vazio se não há o que imprimir) e o relato da
// operação no núcleo (null em show, stats, linhas ignoradas e erros de sintaxe).
public record Execucao(String saida, Relato relato) {
}
