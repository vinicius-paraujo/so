package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Frame;

// Padrão Strategy: o laço do Simulador é o mesmo para todos; só a escolha da vítima muda.
public interface AlgoritmoSubstituicao {

    // Nome exibido em "Algoritmo:" no resumo.
    String nome();

    // Chamado apenas com todos os frames ocupados; devolve o índice do frame da vítima.
    // Em empate, a vítima é a página carregada há mais tempo (menor cargaEm).
    int escolheVitima(Frame[] frames, int instante);
}
