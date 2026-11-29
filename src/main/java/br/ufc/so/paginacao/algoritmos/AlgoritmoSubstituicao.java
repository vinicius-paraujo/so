package br.ufc.so.paginacao.algoritmos;

import br.ufc.so.paginacao.nucleo.Frame;

// Padrão Strategy: o laço do Simulador é o mesmo para todos; só a escolha da vítima muda.
public interface AlgoritmoSubstituicao {

    // Nome exibido em "Algoritmo:" no resumo.
    String nome();

    // Chamado apenas com todos os frames ocupados; devolve o índice do frame da vítima.
    // Em empate, a vítima é a página carregada há mais tempo (menor cargaEm).
    int escolheVitima(Frame[] frames, int instante);

    // Chamado depois de cada referência, já com a página carregada ou acessada. Permite a um
    // algoritmo manter estado periódico (o NRU zera os bits R) sem regras específicas no laço.
    default void aposReferencia(Frame[] frames, int instante) {
    }

    // Posição do ponteiro, para algoritmos que têm um (Clock); null nos demais. Usado só na visualização.
    default Integer ponteiro() {
        return null;
    }
}
